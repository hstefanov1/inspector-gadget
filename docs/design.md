# inspector-gadget design

> **Status:** draft. Nothing is implemented yet.

## 1. Overview

inspector-gadget is a Java tool that reviews GitLab merge requests with an LLM. It looks at merge requests labeled `inspector-gadget`, checks the changes, and comments on issues, bad practices, and performance or memory problems. It runs in a loop on a developer machine until it is stopped.

## 2. Requirements

1. Never post duplicate comments and never review the same changes twice.
2. Store state in an H2 database file in the user's home directory, named after the repo (`~/inspector-gadget.mv.db`).
3. Run from time to time in a loop until stopped. A second instance must not start (lock file), and iterations of the loop must not overlap.
4. If a merge request is labeled and has comments from the tool but no database record exists, log a warning and skip the review (metadata mismatch, something was lost).
5. Expose Swagger endpoints to check the system status.
6. A merge request with no issues still gets a comment saying it was reviewed.
7. Merge requests that are closed, merged, or deleted have their metadata marked for deletion a week later, and the loop purges it once that time is reached.

## 3. Technology decisions

| Area               | Decision                                                                                                   |
|--------------------|------------------------------------------------------------------------------------------------------------|
| Language and build | Java 21, Maven                                                                                             |
| Framework          | Quarkus                                                                                                    |
| Persistence        | Plain JDBC with hand-written SQL, H2 file database, Liquibase for schema changes (no ORM, no Panache)      |
| LLM                | Anthropic first, behind a swappable `LlmClient` interface. Default model `claude-sonnet-5-5`, configurable |
| Platform           | GitLab (gitlab.com) only for now, one project access token per project                                     |
| Scheduling         | `quarkus-scheduler` with concurrent execution set to skip                                                  |
| API docs           | SmallRye OpenAPI with Swagger UI                                                                           |
| Health             | `quarkus-smallrye-health`, endpoints under `/q/health` for start scripts and Kubernetes                    |
| Config             | YAML file mapped with `@ConfigMapping`                                                                     |
| Group ID           | `io.github.hstefanov1.inspectorgadget`, also the base package. Artifact ID `inspector-gadget`              |

## 4. Architecture

```mermaid
flowchart TD
  subgraph Startup
    LOCK["StartupGuard \n (exclusive file lock)"] --> CONFIG["StartupConfig \n (projects and tokens)"]
  end
  SCH["ReviewScheduler \n (no overlapping runs)"] --> ORCHESTRATOR["ReviewOrchestrator"]
  CONFIG --> ORCHESTRATOR
  ORCHESTRATOR -->|" for each project "| RS["ReviewService"]
  RS -->|" 1. list MRs with the inspector-gadget label "| GL["GitLabClient \n (one token per project)"]
  GL --> GITLAB_API[("GitLab API")]
  RS -->|" 2. metadata check and last reviewed SHA "| REPO["ReviewRepository"]
  REPO --> DB[("H2 file in home dir")]
  RS -->|" 3. fetch new changes "| GL
  RS -->|" 4. review diff "| LLM{{"LlmClient \n (interface)"}}
  LLM --> ANT["AnthropicClient"]
  ANT --> ANTHROPIC_API[("Anthropic API")]
  RS -->|" 5. validate findings "| FV["FindingValidator"]
  RS -->|" 6. post inline comments and summary note "| GL
  RS -->|" 7. save state "| REPO
  API["ReviewController \n (REST and Swagger UI)"] --> REPO
  API --> ORCHESTRATOR
```

### Components

- **StartupGuard:** takes an exclusive file lock on `~/inspector-gadget.lock` at startup. If the lock is held, the app exits with a clear message. The OS releases the lock if the process dies.
- **StartupConfig:** loads `~/inspector-gadget.yml` and fails fast if a referenced environment variable is missing or empty.
- **ReviewScheduler:** triggers a run every 30 minutes by default. Overlapping runs are skipped.
- **ReviewOrchestrator:** shared guard for scheduled and manual runs. Iterates over the configured projects.
- **ReviewService:** the review flow for one project (section 5).
- **GitLabClient:** all GitLab HTTP calls, with the project's token.
- **LlmClient / AnthropicClient:** turns one file's diff into a list of findings or a typed failure.
- **FindingValidator:** checks lines against the MR diff, removes duplicates, applies the comment cap.
- **ReviewRepository:** JDBC access to the H2 database.
- **ReviewController:** REST endpoints (section 11).

## 5. Review flow

Each run does three things per project, in this order:

1. **Review** the open, non-draft merge requests that carry the label.
2. **Reconcile** tracked merge requests that are no longer in that list: fetch each one directly by IID and update its deletion mark.
3. **Purge** every record whose `delete_after` time has passed.

For each labeled merge request:

1. Check metadata consistency (section 6). Skip if mismatched.
2. Compare the head SHA with the saved one. If unchanged, do nothing.
3. Fetch the changes since the last reviewed SHA. If that SHA no longer exists (force-push), fall back to the full diff.
4. For each changed file, one at a time:
    - Skip it if the extension is not included or its diff exceeds the size limit, and record the reason.
    - Skip it if its diff hash matches the one already reviewed.
    - Widen each changed block with context lines from the file at the head commit.
    - Send it to the `LlmClient` and record the result.
5. Validate findings and apply the comment cap.
6. Post inline comments, then one summary note.
7. Save the new state. A file that failed transiently is not marked reviewed and is retried in the next iteration.

## 6. Duplicate prevention and metadata consistency

Three layers prevent repeated work and repeated comments:

- **Watermark per merge request:** the last reviewed head SHA. Only changes after it are reviewed.
- **Per-file tracking:** each file's status and the hash of the diff that was sent. Only failed files are retried, and an unchanged file is never reviewed twice, even after a force-push.
- **Fingerprints:** every posted finding is identified by the file path, the text of the flagged line, and the category. The model's wording and the line number are ignored, because both change between runs.

Consistency between the tool's comments on the merge request (found through the hidden marker) and the database:

| Tool comments on MR | Database record | Action                                                                                                |
|---------------------|-----------------|-------------------------------------------------------------------------------------------------------|
| No                  | No              | First review                                                                                          |
| Yes                 | Yes             | Review changes since the saved SHA                                                                    |
| Yes                 | No              | Log a warning and skip the review (mismatched metadata)                                               |
| No                  | Yes             | Log a warning and continue from the saved SHA. Fingerprints stop deleted comments from being reposted |

## 7. Data lifecycle

| Event                                | Action                                                                  |
|--------------------------------------|-------------------------------------------------------------------------|
| MR is closed, merged, or returns 404 | Set `delete_after` to now plus the retention period (7 days by default) |
| MR is reopened before the purge      | Clear `delete_after` and continue from the saved SHA                    |
| Label removed from an open MR        | Leave the data untouched                                                |
| `delete_after` time reached          | Purge the record, its files, and its fingerprints                       |
| 401, 403, or other access errors     | Log an error. Mark nothing for deletion                                 |
| Timeouts or network errors           | Log a warning. Mark nothing for deletion                                |

Only a 404 means the merge request no longer exists.

## 8. Data model (draft)

Three kinds of data, created and changed through Liquibase:

- **Review (per merge request):** project, MR IID, last reviewed head SHA, `delete_after`, timestamps.
- **Review file (per file):** path, status (reviewed, skipped, failed), skip or failure reason, hash of the diff that was sent.
- **Posted finding:** fingerprint, so nothing is posted twice.

Exact columns are decided when the schema is written.

## 9. LLM layer

- **Contract:** one call takes an `LlmRequest` (file path, diff with new-file line numbers, MR title and description) and returns an `LlmResult`: findings, or a typed failure. It does not throw for provider or network problems, and the rest of the app never sees provider details.
- **Finding:** `file`, `line`, `severity` (`high`, `medium`, `low`), `category` (`bug`, `security`, `bad_practice`, `performance`, `memory`, `improvement`), `message`. All comments are in English.
- **Structured output:** the Anthropic client forces a tool call with a JSON schema. The prompt is stored in a resource file.
- **Failures:** six typed kinds (`TOO_LARGE`, `RATE_LIMITED`, `ACCESS_ERROR`, `INVALID_REQUEST`, `TRANSIENT`, `BAD_RESPONSE`) tell the caller whether to skip the file, retry later, or log an error.
- **Retries:** timeout 120 seconds, up to 3 retries with backoff on 429 and 5xx, all configurable.
- **Context and limits:** the diff plus 20 extra lines above and below each changed block, taken from the file at the head commit (configurable). The 1 MB limit applies to what is sent for a file, and a request rejected for length is treated as a skipped file. One file at a time keeps memory bounded.
- **Line numbers:** not trusted. The validator confirms each line against the MR diff.

## 10. GitLab layer

Operations the rest of the app uses:

- List open merge requests with the label for a project (paginated)
- Fetch one merge request by IID (state, head SHA, diff refs), which also reveals closed, merged, or 404
- Fetch the changes since a given SHA, and a file's content at the head commit
- Read existing discussions to find the hidden marker
- Post an inline comment and post a note

Notes:

- Draft merge requests are skipped until marked ready.
- Inline comments need the MR's diff refs. Findings are validated against the MR diff, not only the incremental one.
- A finding that cannot be anchored to a diff line goes into the summary note.
- All list calls are paginated, one page at a time.

### Comment format

- **Visible signature on top** of every comment, so anyone can see the tool's name. It lives in one formatter, so moving it to a footer later is a one-place change.
- **Hidden marker:** an HTML comment (not shown by GitLab) with the tool name and machine-readable data. Inline comments carry the fingerprint. The summary note carries the reviewed head SHA.
- **Inline comment:** first line like `inspector-gadget · high · bug`, then the message.
- **Summary note:** one new note per review run. It lists the counts, the skipped files and the files with an unusable model answer, each with the reason, findings that could not be anchored, and how many findings were cut by the cap. If there are no issues, it says the merge request was reviewed and nothing was found.
- **Comment cap:** 30 inline comments per merge request by default, most severe first.
- **Author name:** name the project access token `inspector-gadget`. GitLab shows the token's bot user, and the name should follow the token's name (to be verified).

## 11. Configuration and REST API

Config file at `~/inspector-gadget.yml`, loaded from outside the jar. Tokens are read from environment variables and never stored in the file.

```yaml
inspector-gadget:
  interval: 30m
  label: inspector-gadget
  retention: 7d

  llm:
    provider: anthropic
    model: claude-sonnet-5-5
    api-key-env: ANTHROPIC_API_KEY
    timeout: 120s
    max-retries: 3
    max-output-tokens: 8192

  review:
    max-file-diff-size: 1MB
    context-lines: 20
    max-inline-comments: 30
    file-extensions: [ java, xml, yml, yaml, properties ]

  gitlab:
    base-url: https://gitlab.com
    projects:
      - id: 12345678
        token-env: GITLAB_TOKEN_BACKEND
      - id: 87654321
        token-env: GITLAB_TOKEN_FRONTEND
```

REST API, documented in Swagger UI:

| Endpoint       | Purpose                                                                     |
|----------------|-----------------------------------------------------------------------------|
| `GET /status`  | Running or idle, last run time and result, next scheduled run               |
| `GET /reviews` | Tracked merge requests with last reviewed SHA and any `delete_after`        |
| `POST /start`  | Manual start. Returns 202 Accepted, or 409 Conflict if a run is in progress |

A manual run uses the same guard as the scheduler, so it can never overlap a running iteration, and it does not change the schedule. The endpoints have no access restriction.

Health checks come from `quarkus-smallrye-health` under `/q/health` (liveness and readiness), so a start script or Kubernetes can tell when the app is up. They are separate from `/status`, which carries the application details (last run, next run).

## 12. Error handling

| Situation                                         | Behavior                                                                              |
|---------------------------------------------------|---------------------------------------------------------------------------------------|
| Missing token or API key variable at startup      | Fail fast with a clear error                                                          |
| 401, 403, or other access errors                  | Log an error. Nothing is changed or marked for deletion                               |
| LLM spending limit (429)                          | Log an error. Not retried                                                             |
| LLM 429 or 5xx                                    | Retry with backoff, then treat as temporary and retry in a later iteration            |
| Timeouts and network errors                       | Log a warning. The file stays unreviewed and is retried next iteration                |
| Unusable LLM answer (cut off or without findings) | Log a warning. Not retried unless the file's diff changes. Listed in the summary note |
| Request too long                                  | Skip the file and list it in the summary                                              |
| Lock file already held                            | Exit with a message                                                                   |

## 13. Build order

1. LLM layer: interface, Anthropic client, prompt, findings parsing.
2. GitLab client.
3. Database and review logic, including the metadata check and the data lifecycle.
4. Scheduler, lock file, and status API.

## 14. Open items

- Verify the exact GitLab endpoints and token permissions in the current docs.
- Verify Quarkus defaults (listening address, YAML config extension) in the current docs.
- Check how the token name is displayed as the comment author.
- Check Anthropic prompt caching in the current docs.
- Define the exact database columns.
- Verify how Anthropic reports a prompt that is too long (the client recognizes the 400 error by its message text), and whether the 1 MB default can exceed the model's context window.

# inspector-gadget

> **Status:** design phase. Nothing is usable yet.

A Java tool that reviews GitLab merge requests with an LLM. It watches the merge requests labeled
`inspector-gadget`, reviews their changes, and comments on bugs, bad practices, performance and
memory problems, and possible improvements.

## Planned features

This list is a starting point and may change as the design settles.

- Reviews only open, non-draft merge requests labeled `inspector-gadget` (GitLab only for now, with
  multiple projects and tokens)
- Inline comments on the changed lines, plus a summary note after every review
- Never reviews the same changes twice and never posts duplicate comments
- Runs in a loop until stopped, with a lock file so only one instance can run
- Manual start and status endpoints, documented with Swagger UI
- Swappable LLM provider (Anthropic first)
- Built with Java 21, Maven and Quarkus, with state kept in an H2 file database

See the [design document](docs/design.md) for details.

## License

[MIT](LICENSE)

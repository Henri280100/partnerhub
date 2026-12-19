# Cline configuration for PartnerHub

Follows official Cline layout:

- **Rules** (always loaded): `.cline/rules/*.md` and `.clinerules/*.md`
- **Skills** (on-demand): `.cline/skills/<name>/SKILL.md` with YAML frontmatter
- **Architecture**: `.cline/architecture/overview.md`
- Cross-tool: root `AGENTS.md`

## Rules (always on)

| File | Purpose |
|------|---------|
| 01-coding-standards.md | Style, secrets, generated code |
| 02-architecture.md | System shape and data flow |
| 03-java-spring.md | Controllers, services, sync locks |
| 04-react.md | UI structure and patterns |
| 05-constraints.md | What not to add unless asked |

## Skills (loaded when relevant)

| Skill | Use when |
|-------|----------|
| spring-boot-module | Adding entity/repo/service/controller |
| react-workspace | Building or extending the UI shell |
| odata-client | Writing S4 clients against generated VDM |

## How Cline uses this

- Rules are injected into every task.
- Skills activate when the request matches the skill description (or via `/skill-name`).
- See [Cline Rules](https://docs.cline.bot/customization/cline-rules) and [Cline Skills](https://docs.cline.bot/customization/skills).

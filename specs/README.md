# Specs (Spec-Driven Development)

Food App uses [GitHub Spec Kit](https://github.com/github/spec-kit) **without** the automated workflow harness.
Run skills manually in Cursor chat.

## Minimal feature path

| Step | Skill | Output |
|---|---|---|
| 1. Intake / brainstorm | `/speckit-brainstorm` | Intake Brief |
| 2. Specify | `/speckit-specify` | `specs/<nnn-name>/spec.md` |
| 3. Plan | `/speckit-plan` | `plan.md` (+ design notes) |
| 4. Tasks | `/speckit-tasks` | `tasks.md` |
| 5. Implement | `/speckit-implement` | code |
| 6. Review | `/speckit-review` | verdict |

Optional: `/speckit-clarify`, `/speckit-checklist`, `/speckit-analyze`, `/speckit-converge`.

## Prompts (task intake)

Reusable paste-ready prompts:

- [`prompts/brainstorm.md`](prompts/brainstorm.md)
- [`prompts/feature-intake.md`](prompts/feature-intake.md)
- [`prompts/review.md`](prompts/review.md)

## Project rules of the road

- Constitution: `.specify/memory/constitution.md`
- Cursor rules: `.cursor/rules/`
- CMP skill: `.cursor/skills/cmp-clean-architecture/`

Feature folders are created by `/speckit-specify` as `specs/<nnn-short-name>/`.

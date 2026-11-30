# Feature intake prompt

Fill the blanks, then paste into chat with `/speckit-brainstorm` or go straight to `/speckit-specify`.

```text
Feature working title: <name>

Problem / why now:
<...>

Primary user:
<...>

Must-have for v1:
- ...

Explicitly out of scope:
- ...

Happy path (3–7 steps):
1. ...

Failure / empty / offline behavior:
- ...

Data that must survive app restart:
- ...

Depends on existing modules/features:
- ...

Success looks like:
- ...
```

## After intake

1. `/speckit-brainstorm` — refine if still fuzzy  
2. `/speckit-specify` — write `spec.md` (what/why)  
3. `/speckit-plan` — design against Food App stack  
4. `/speckit-tasks` → `/speckit-implement` → `/speckit-review`

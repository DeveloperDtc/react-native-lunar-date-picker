---
name: commit
description: Create commits or suggest commit messages for react-native-lunar-date-picker using this repository’s Conventional Commits rules.
---

# Commit messages for this repository

When asked to suggest or refine a commit message for `react-native-lunar-date-picker`:

1. Read `git log --oneline -10` to match the project's recent style.
2. Inspect the relevant staged or unstaged diff and summarize the actual change before choosing a type and scope. If no diff is available, use the changes the user described and say when context is insufficient.
3. Return one concise commit subject. For a complex change, also offer one alternative with a short body. Do not stage files or create a commit unless the user explicitly asks. When asked to commit, stage only changes relevant to that commit and create the local commit; never push unless the user explicitly asks.

Use this format:

```text
<type>(<scope>): <short description>
```

The scope is optional. Use `(ios)`, `(android)`, or `(js)` only when the change is limited to that platform or layer. Omit the scope when a change spans platforms.

Choose a type that matches the change:

- `feat`: adds functionality
- `fix`: corrects a bug
- `refactor`: changes code without adding a feature or fixing a bug
- `chore`: supporting work such as dependency, configuration, or README updates
- `release`: prepares a version release

Write the subject in English and lowercase. Keep it to 72 characters or fewer, with no final period, exclamation mark, or emoji. Preserve version notation in release subjects. Example: `release: [0.1.19]`.

Examples:

```text
fix(ios): ensure toast overlays all screens
fix: improve toast keyboard handling on iOS
refactor: rename field
chore: upgrade nitro 0.25.2 -> 0.26.2
chore: update readme
release: [0.1.19]
```

## Release commits

Before creating a release commit, update `CHANGELOG.md` to reflect the correct release version and its changes. Review it together with the release changes before committing.

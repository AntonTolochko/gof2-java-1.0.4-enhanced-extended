# Protecting main

[Русский](README.ru.md) · [Project](../../README.md) · [All guides](../README.md)

The repository has one maintainer. A coding agent acting for that account should be able to open, verify and merge an authorized PR without a second account. GitHub enforces rules by account and branch. It cannot identify the model that prepared a change.

## Check the live rules

From the repository root with GitHub CLI, inspect the rules currently enforced on `main`.

```sh
gh api 'repos/{owner}/{repo}/branches/main' --jq '.protected'
gh api 'repos/{owner}/{repo}/rules/branches/main' --paginate
```

For the [intended ruleset](../../.github/rulesets/main.json), expect `true` and the following three rules. An empty list means no active ruleset rules match this ref. Classic protection can also mark the branch protected. If access is denied, report the unknown state and use a PR anyway.

| Rule | Effect |
| --- | --- |
| `pull_request` | Changes go through a PR. Zero required approvals, no code owner or last-push approval. |
| `non_fast_forward` | Block force pushes. |
| `deletion` | Prevent deletion of `main`. |

The file describes the desired policy. Committing it does **not** activate GitHub protection. Keep the bypass list empty. Additional required checks can block all merges if their jobs cannot run on every relevant PR. Enable them only after verifying the jobs and their names. Use a merge commit for integrations that preserve the original commit IDs.

## Apply once with repository administration access

Review existing rules in [Settings → Rules → Rulesets](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/settings/rules). If a matching rule already exists, compare its settings and preserve stronger protections. For a new rule, choose **New ruleset → Import a ruleset**, select `.github/rulesets/main.json` and confirm **Active**, only `refs/heads/main` and no bypass actors. Save and repeat the live checks above. Use the same page to inspect bypass actors.

An administrator with GitHub CLI can alternatively create the rule once from a reviewed checkout of this repository. The command creates a new ruleset on each successful run.

```sh
gh api --method POST repos/AntonTolochko/gof2-java-1.0.4-enhanced-extended/rulesets --input .github/rulesets/main.json
```

A GitHub App can have permission to publish branches and merge PRs while lacking `Administration: write`. If creation returns `403 Resource not accessible by integration`, have the owner import the file. Keep credentials outside the repository and chat.

## Prevent local mistakes

On a trusted checkout, review [the hook](../../tools/git-hooks/pre-push) and [installer](../../tools/git-hooks/install.sh). Run this once per clone from a POSIX shell such as Git Bash.

```sh
sh tools/git-hooks/install.sh
```

The installer copies the hook into Git's local hooks directory. It leaves existing hooks and custom `core.hooksPath` settings intact. Linked worktrees share the installed copy. Switching branches does not replace it. To update an existing copy, inspect both versions first and preserve any other hook logic.

The guard checks the **remote destination** of each update. It rejects the whole push if any update targets `refs/heads/main`, including deletion and `HEAD:main`. It allows topic branches and tags. New clones need their own installation. GitHub API clients, web edits and clients that skip hooks rely on server protection.

If a push is rejected, keep the local commits. From a clean checkout containing the intended commits, switch to a new topic branch with `git switch -c topic-name`, choose a unique name and push it with `git push -u origin topic-name`. Review the diff against the intended base before opening a PR. Do not reset local work or test enforcement by pushing to the real `main`.

## Resume work safely

Read [AGENTS.md](../../AGENTS.md) and the [PR template](../../.github/pull_request_template.md). For an existing PR, use `gh pr view NUMBER --json isDraft,baseRefName,headRefName,headRefOid,body` or the GitHub client. Compare the latest SHA with the tested revision. Use `git diff --check BASE...HEAD` and `git diff --stat BASE...HEAD` with the actual base ref, such as `origin/main`. For a multi-branch integration, also inspect what will reach the final target.

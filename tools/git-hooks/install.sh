#!/bin/sh
# Run from the repository root. Install a fixed copy shared by its worktrees.
set -eu
cd "$(git rev-parse --show-toplevel)"
source_hook=tools/git-hooks/pre-push
if git config --get core.hooksPath >/dev/null; then
    echo 'Custom core.hooksPath in use. Review it and integrate the guard manually.' >&2
    exit 1
fi
hook=$(git rev-parse --git-path hooks/pre-push)
if [ -L "$hook" ] || [ -e "$hook" ]; then
    if [ -f "$hook" ] && [ -x "$hook" ] && cmp -s "$source_hook" "$hook"; then
        echo 'The main guard is already installed.'
        exit 0
    fi
    echo 'Existing pre-push hook left intact. Integrate the guard manually.' >&2
    exit 1
fi
mkdir -p "$(dirname "$hook")"
set -C
cat "$source_hook" > "$hook"
chmod +x "$hook"
echo 'Installed the main guard for this clone.'

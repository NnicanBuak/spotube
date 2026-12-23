#!/usr/bin/env bash
# Print a release channel only for a version tag or an integration of upstream master.
set -euo pipefail

if [[ $GITHUB_REF_TYPE == tag ]]; then
  number='(0|[1-9][0-9]*)'
  if [[ $GITHUB_REF_NAME =~ ^v$number\.$number\.$number-fork\.[1-9][0-9]*$ ]]; then
    echo stable
  fi
  exit 0
fi

[[ $GITHUB_REF_NAME == master && $BEFORE != 0000000000000000000000000000000000000000 ]] || exit 0
# A normal single-parent push only qualifies if it is an upstream fast-forward.
git merge-base --is-ancestor "$BEFORE" "$GITHUB_SHA" || exit 0
git fetch --quiet --no-tags https://github.com/team-spotube/spotube.git refs/heads/master
upstream=$(git rev-parse FETCH_HEAD)
if git merge-base --is-ancestor "$GITHUB_SHA" "$upstream"; then
  echo upstream
  exit 0
fi

# Check the actual merge parents, regardless of the merge message.
# Ignore any upstream commits already present on the fork's first parent.
read -ra parents <<< "$(git show -s --format=%P "$GITHUB_SHA")"
for parent in "${parents[@]:1}"; do
  if git merge-base --is-ancestor "$parent" "$upstream" &&
     ! git merge-base --is-ancestor "$parent" "${parents[0]}"; then
    echo upstream
    exit 0
  fi
done

#!/usr/bin/env bash
set -euo pipefail

project_dir=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd -P)
workspace=$(dirname -- "$project_dir")

for module in voxelite voxelient voxeliver; do
    target="$workspace/$module"
    if [[ ! -e "$target" && ! -L "$target" ]]; then
        git clone "https://github.com/archan0621/$module.git" "$target"
    elif [[ ! -d "$target" || "$(git -C "$target" rev-parse --show-toplevel 2>/dev/null)" != "$target" ]]; then
        printf 'Expected a Git checkout at %s\n' "$target" >&2
        exit 1
    fi
    git -C "$target" log -1 --format="$module %h %s"
done

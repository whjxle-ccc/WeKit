#!/usr/bin/env bash
# Merge the latest upstream WeKit dev into this fork and re-apply the kitty rename.
#
# Usage:
#   tools/sync-upstream.sh            # merge + rebrand + commit (no push)
#   tools/sync-upstream.sh --push     # also push to origin/dev and trigger CI
set -euo pipefail
cd "$(dirname "$0")/.."

PUSH=0
[[ "${1:-}" == "--push" ]] && PUSH=1

echo "==> fetching upstream"
git fetch upstream --tags

echo "==> merging upstream/dev"
if ! git merge --no-edit upstream/dev; then
    cat <<'EOF'

!! merge stopped on conflicts.
   Resolve them, then re-run this script (it skips the merge once dev is clean).
   Files usually worth a manual look after a rebrand:
     gradle/libs.versions.toml      miuix snapshot versions get retired upstream
     .github/scripts/verify-*.py    package-name expectations
     crates/kitty-native/build.rs   -Wno-error / -lunwind patch for NDK r30 libvpx
EOF
    exit 1
fi

echo "==> re-applying the kitty rename"
python3 tools/rebrand.py

echo "==> checking build glue that upstream tends to change"
grep -n '^miuix = \|^miuix-shader-version = ' gradle/libs.versions.toml || true
grep -n 'EXPECTED_BOOTSTRAP_CERT_SHA256' .github/scripts/verify-dual-apk.py || true
grep -n 'LDFLAGS\|Wno-error' crates/kitty-native/build.rs || true

if git diff --quiet && git diff --cached --quiet; then
    echo "==> nothing to commit, already up to date"
    exit 0
fi

git add -A
git commit -m "chore: sync upstream dev + re-apply kitty rebrand"

if [[ $PUSH -eq 1 ]]; then
    echo "==> pushing"
    git push origin dev
    if command -v gh >/dev/null 2>&1; then
        gh workflow run kitty-build.yml --ref dev || true
    else
        echo "    trigger the build manually: Actions -> kitty build -> Run workflow"
    fi
fi

echo "==> done"

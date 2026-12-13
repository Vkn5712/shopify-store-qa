#!/usr/bin/env bash
# Fetches the system under test: Shopify's Hydrogen starter, pinned to a known commit so a
# change upstream cannot silently change what the tests test. It runs against mock.shop and
# needs no Shopify account.
set -euo pipefail
STORE_REPO=https://github.com/Shopify/mock-shop-starter.git
STORE_COMMIT=bb4dfb45422446aa00caff3af95a13f0efd09dd3
cd "$(dirname "$0")/.."
if [[ ! -d store/.git ]]; then
  git clone --quiet "$STORE_REPO" store
fi
git -C store fetch --quiet --depth 1 origin "$STORE_COMMIT"
git -C store checkout --quiet "$STORE_COMMIT"
[[ -f store/.env ]] || cp store/.env.example store/.env
# The dev server falls back to mock.shop when this is unset; the production preview server does not.
grep -q '^PUBLIC_STORE_DOMAIN=' store/.env || echo 'PUBLIC_STORE_DOMAIN=mock.shop' >> store/.env
echo "store/ at $(git -C store rev-parse --short HEAD)"

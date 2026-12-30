# Cassidy Business

**The DeWitt Digital & Creative Services storefront app.** Browse the
shop's printable products and creative services, in English or Spanish,
and place an order by email — no account, no checkout maze.

Built by [DeWitt Digital & Creative Services](https://github.com/dewittinfl1-create).

## What's inside

Five tabs, with a one-tap English/Español toggle:

- **Shop** — the printable catalog (budget kits, planners, wedding packs,
  and more) with prices.
- **Services** — review replies, social content packs, business hub pages,
  resumes, translation, and monthly retainers.
- **Order** — a simple form that hands off to your email app, pre-addressed
  and pre-filled. Nothing is sent until you press send in your own mail app.
- **Chat** — quick ways to reach the business.
- **About** — who we are.

The catalog is cached in the app so it opens instantly and works offline;
the live shop always governs if a price has changed since.

## Privacy & safety

- Permissions: **INTERNET** and **ACCESS_NETWORK_STATE** only.
- The built-in web view is locked down: HTTPS only, an allowlist of the
  business's own shop domains, and no JavaScript bridges.
- No account, no ads, no tracking, no analytics. The app collects nothing.

## Requirements

- Android 12 (API 31) or newer.

## Building

Framework-only Java — no Gradle, no AndroidX, no third-party dependencies.
`manual-build/build.sh` builds and signs with your own keystore supplied
through environment variables (`ANDROID_SDK`, `KS_FILE`, `KS_PASS`,
`KS_ALIAS`).

## License

Apache License 2.0 — see [LICENSE](LICENSE).

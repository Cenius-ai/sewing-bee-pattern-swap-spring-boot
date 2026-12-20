# Sewing Bee Pattern Swap — Spring Boot marketplace platform reference implementation

Need a self-hosted marketplace platform? **Sewing Bee Pattern Swap** is the open-source answer: a Spring Boot project you can clone, run, and own. Sewing Bee Pattern Swap is a server-rendered Spring Boot 3 + Thymeleaf community app where members register with email and password, list dress patterns (with a size range) and fabric remnant bundles, and swap them th…. Every Sewing Bee Pattern Swap line of code is here — no stripped demo, no paywalled features. Apache-2.0-licensed; [remix Sewing Bee Pattern Swap on cenius.ai](https://cenius.ai/marketplace/p/sewing-bee-pattern-swap?ref=gh&utm_campaign=sewing-bee-pattern-swap-spring-boot) for a bespoke custom version.


[![License: Apache 2.0](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE) ![Stack](https://img.shields.io/badge/Stack-Spring%20Boot-3b82f6) [![Built with cenius.ai](https://img.shields.io/badge/Built%20with-cenius.ai-8b5cf6)](https://cenius.ai)

[![Open in cenius.ai](https://img.shields.io/badge/▶%20Open%20%26%20edit%20in-cenius.ai-8b5cf6?style=for-the-badge)](https://cenius.ai/marketplace/p/sewing-bee-pattern-swap?ref=gh&utm_campaign=sewing-bee-pattern-swap-spring-boot)

> **▶ [Open & edit in cenius.ai](https://cenius.ai/marketplace/p/sewing-bee-pattern-swap?ref=gh&utm_campaign=sewing-bee-pattern-swap-spring-boot)** — one click to an editable workspace: describe changes in plain English, get an instant preview, one-click deploy and host. Modifications made on the platform come with full rebrand & relicense rights.

_Local clone? See [Quick start](#quick-start) below. cenius.ai is the zero-setup path._

## Demo

![Sewing Bee Pattern Swap — marketplace platform](.github/media/poster.png)

![Sewing Bee Pattern Swap demo — marketplace platform built with Spring Boot](.github/media/hero_flagship.gif)

📽 **[Demo video on cenius.ai](https://cenius.ai/marketplace/p/sewing-bee-pattern-swap?ref=gh&utm_campaign=sewing-bee-pattern-swap-spring-boot)** — the complete run-through · [MP4](.github/media/demo.mp4)

## Screenshots

<img src=".github/media/shot-1.png" width="32%" alt="Sewing Bee Pattern Swap marketplace platform screenshot 1"/> <img src=".github/media/shot-2.png" width="32%" alt="Sewing Bee Pattern Swap marketplace platform screenshot 2"/> <img src=".github/media/shot-3.png" width="32%" alt="Sewing Bee Pattern Swap marketplace platform screenshot 3"/>

## Architecture

The repository contains 111 files of Spring Boot source, organised under `data/`, `src/`. `install.sh` wires up dependencies and loads seed records; after it runs the app has real data to show. See [`INSTALL.md`](INSTALL.md) for complete setup instructions.

## Features

- Email/password member accounts
- Browse dress patterns by size range
- List and manage a pattern
- Swap request with owner accept or decline
- Fabric remnant bundle swaps
- Monthly bee meetings and member projects
- Member dashboard

## Quick start

```bash
./install.sh   # installs dependencies + seeds demo data
```

See [`INSTALL.md`](INSTALL.md) for full setup and usage instructions.

## Usage guide

Sign in at <http://localhost:8080/login> with **cenius@cenius.ai / cenius**. Every screen below is
reachable from the top bar; nothing is hidden behind an admin area.

### 1. Browse patterns by the size you sew

1. Open **Patterns** in the top bar.
2. Type `12` into *Size you sew* and press **Apply filters**.
3. The result count line updates, and only patterns whose size range brackets 12 stay in the table —
   a 6–16 shirt matches, a coat listed as 18–22 does not.
4. Add a garment type (*Dress*) and a keyword (*Deer*) to narrow further. The filters are in the URL, so
   reloading or bookmarking the page keeps them.
5. A combination with no matches explains that nothing matches and offers **Clear the filters**.

### 2. Ask for a pattern

1. Open any pattern you do not own, for example *Deer & Doe Myosotis dress*.
2. Write a note ("I can swap you a Liberty lawn bundle") and press **Request this pattern**.
3. The panel now shows your request as **Pending**, and the request appears under **Requests → Requests you
   sent**. While it is pending you can withdraw it.
4. Asking twice for the same listing is refused with an inline note; you cannot request your own listing.

### 3. Answer a request as the owner

_Full guide: [`USAGE.md`](USAGE.md)_

## FAQ

### How do I self-host Sewing Bee Pattern Swap?

Everything you need ships in this repo: clone it, run `./install.sh` to install dependencies and seed demo data, then follow [`INSTALL.md`](INSTALL.md) to start it. No external services required.

### What technologies are in Sewing Bee Pattern Swap's stack?

Sewing Bee Pattern Swap runs on Spring Boot. This repo holds the full production source: you can inspect every part of it before deploying. Highlights include list and manage a pattern.

### Can I change Sewing Bee Pattern Swap without writing code?

[cenius.ai](https://cenius.ai/marketplace/p/sewing-bee-pattern-swap?ref=gh&utm_campaign=sewing-bee-pattern-swap-spring-boot) handles the implementation. Tell it what you want in everyday words, pick up the updated build. No coding needed.

### Can I remove the Sewing Bee Pattern Swap name and use my own?

Yes. The MIT license lets you remove the original branding and ship under your own name. For a guided approach, [remix it on cenius.ai](https://cenius.ai/marketplace/p/sewing-bee-pattern-swap?ref=gh&utm_campaign=sewing-bee-pattern-swap-spring-boot): you get a fresh build with full rebrand and relicense rights.

### Does the Sewing Bee Pattern Swap license allow commercial use?

Yes — it ships under the Apache-2.0 license, which permits commercial use, modification and redistribution. The full text is in [LICENSE](LICENSE).

## License & rebranding

Released under the [Apache License 2.0](LICENSE) (© 2026 Cenius AI) — free for personal and commercial use. The Cenius name/logo are trademarks (see NOTICE).

**Need a customized version?** [Remix this app on cenius.ai](https://cenius.ai/marketplace/p/sewing-bee-pattern-swap?ref=gh&utm_campaign=sewing-bee-pattern-swap-spring-boot) — modifications made on the platform come with **full rebrand & relicense rights** over your derivative.

## Built with cenius.ai

This entire application — code, design, seeded demo data — was generated on **[cenius.ai](https://cenius.ai)** from a plain-English description.

- 🚀 [Build your own app on cenius.ai](https://cenius.ai)
- 🎛️ [Remix Sewing Bee Pattern Swap on the marketplace](https://cenius.ai/marketplace/p/sewing-bee-pattern-swap?ref=gh&utm_campaign=sewing-bee-pattern-swap-spring-boot) — open it in a workspace, prompt for changes, and ship your own version.

More open-source apps: [the Cenius-ai catalog](https://github.com/Cenius-ai) · [showcase index](https://github.com/Cenius-ai/showcase)

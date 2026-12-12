# Nova-Orbit
Android terminal for local shell sessions and on-device workflows. Early preview.

## Offline starter pack

**In development. The starter pack is not available for download yet.**

The goal is at least **300 everyday commands available offline** after installing Nova Orbit. The starter pack will prioritize shell navigation, file and text operations, archives, JSON, and basic developer workflows. The full 869-command reference is a compatibility checklist, not a list of commands already supported.

## Package workflow

1. Open Nova Orbit and run a bundled command without a network connection.
2. For an optional tool, find its package and request it with `pkg install <package>`. This is planned syntax.
3. Check the package's signature, contents, version, architecture, and dependencies before installing it in the appropriate runtime. Optional packages are not downloaded automatically.
4. If a command requires a distro-specific tool, use its supported Linux environment. Android app permissions still apply.

Nova Orbit is developing its own terminal runtime and package workflow.

## What counts as verified

| Milestone | Release gate |
| --- | --- |
| Offline command pack | Run each advertised starter command from the Nova Orbit terminal with networking disabled. |
| Nano and Vim | Open, edit, save, and reopen a file in both editors from the app. |
| Optional packages | Install multiple compatible packages on request and run their commands from the app. |
| Keyboard shortcuts | Verify F1–F12 and editing shortcuts in the relevant terminal and editor modes. |
| Combined preview | Recheck the milestones in one signed APK and record the Android version, architecture, and test environment. |

Desktop Linux tests and command-name lookups are useful for development. They are recorded separately from Android app results.

## Website

The static site source is in [`site/`](site/), with `site` as the Vercel project root. Preview locally with `python3 -m http.server 8000 --directory site` and open `http://localhost:8000`.

No public APK is currently published. See the [public release checklist](docs/public-release.md) for the evidence required before enabling the download.

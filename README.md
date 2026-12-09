# Quiet

**Your phone, calmer by default.**

Quiet is a deliberately simple Android app that reduces notification noise with almost zero configuration.

---

## Why Quiet is different

Most existing tools fail because of high setup friction, empty defaults, complex rule builders, punitive design, fragmentation, and cloud tracking.

Quiet is built against every one of those failures:

| Problem                        | Quiet’s approach                                      |
|--------------------------------|-------------------------------------------------------|
| Empty defaults                 | Strong opinionated defaults for common noisy apps     |
| Complex configuration          | One-tap learning + almost no settings                 |
| Feels restrictive              | Calm language + soft design                           |
| Multiple tools needed          | Notifications + Focus + Quiet Hours in one place      |
| Cloud / tracking               | Fully local. No accounts. No servers                  |
| High ongoing effort            | Designed so most people rarely open the app again     |

---

## Current features (polished v0.1)

- Strong default classification (social apps start silent, messaging stays urgent)
- Real quieting based on level + Focus mode + Quiet Hours
- Local persistence of learned rules and settings (DataStore)
- Accurate detection of Notification Access permission
- Focus mode that actually suppresses non-urgent notifications
- Quiet Hours with a simple editor (default 22:00–07:00)
- Daily quieted counter
- Quiet Summary notification that shows what was held
- Calm, minimal UI with clear single-permission onboarding
- Lightweight settings screen (only Quiet Hours for now)

---

## How to run

1. Open the `Quiet` folder in **Android Studio** (latest stable)
2. Let Gradle sync
3. Run on a physical Android device (API 26+)
4. Tap **Enable Quiet** and grant Notification Access
5. Quiet starts working immediately

---

## Design principles (kept strict)

1. Defaults first — useful within 30 seconds
2. Learning over configuration
3. Calm, not control
4. Local only
5. Minimal surface area

---

## Still possible later (not required for first useful version)

- Better long-press / system action for “Make quieter”
- Expandable Quiet Summary with ability to release individual notifications
- Simple view of learned rules
- Custom app icon
- Optional export of rules

Quiet is intentionally small and opinionated.

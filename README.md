# Droid Fix Live

**Created by Tarun Chauhan**

Droid Fix Live is an Android troubleshooting companion with device-aware information, guided network checks, Android repair topics, bootloader/root education, Play Integrity guidance, screenshot selection, and GitHub release update checks.

## Current build

- Android 6.0+ (minSdk 23)
- Kotlin + Android Views
- Dark technical interface
- Hindi-first guidance
- GitHub Actions builds a test APK on every push to `main`
- Release APK is attached to a published GitHub Release

## Build APK

Open the **Actions** tab, select **Android Build**, and download the `DroidFixLive-Test-APK` artifact from a successful run.

## Update publishing

Create a GitHub Release with a tag such as `v1.1` and publish it. The workflow attaches the APK. Installed app builds check the latest GitHub Release and offer the APK download. Android still requires the user to approve installation.

## Safety

This project provides educational guidance. It does not unlock devices automatically, root phones, flash firmware, spoof Play Integrity, or bypass security controls. Firmware and boot images must be verified for the exact model and build. Never relock a bootloader or flash an image unless the manufacturer explicitly supports the procedure for that device.

## Web app and Telegram support\n\n- Responsive web app source is in `web/`; GitHub Actions deploys it to GitHub Pages after Pages is enabled for the repository.\n- Telegram support backend is in `worker/` for Cloudflare Workers. It includes `/start`, `/help`, starter troubleshooting replies, and forwarding of unmatched text/photo requests to the configured admin chat.\n- The bot token and webhook/admin secrets must be added as Cloudflare Worker secrets; never commit them. See `docs/TELEGRAM_SETUP.md`.\n- Public bot/channel links are configured in `web/config.js` after the bot username and channel are known.\n- Telegram automation is not live until the Worker is deployed, secrets are configured, and the webhook is registered.\n\n## Current limitations

- Screenshot selection is local; cloud/AI image analysis is not connected.
- Troubleshooting steps are a starter knowledge base, not a guarantee of repair.
- No firmware binaries are bundled. Use official manufacturer sources and verify checksums.
- The first GitHub Actions build is a debug APK, not a Play Store-ready signed release.

## Developer

YouTube: https://www.youtube.com/@TarunChauhan-q5k


## One-time publishing setup

- **Website:** open Repository Settings → Pages → Build and deployment → Source, select **GitHub Actions**, then rerun the Deploy Droid Fix Live Web workflow.
- **Telegram:** deploy the Worker and add its secrets as described in [Telegram setup](docs/TELEGRAM_SETUP.md). The bot token must remain a Cloudflare Worker secret and must never be committed to this repository.
- **Screenshot support:** the Android app now shares the selected image together with device details through the Android share sheet. Choose the configured Telegram bot to send it. The bot forwards screenshots and unmatched requests to the configured admin chat; this is human support, not AI image diagnosis.

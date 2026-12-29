# Droid Fix Live — Feature status

## Present in the starter app
- Device model, Android release, SDK, build ID and fingerprint display.
- Local connectivity status checks and shortcuts to Android Wi-Fi, mobile network and Private DNS settings.
- Starter troubleshooting guidance for bootloop, recovery, system update, slow device and app crashes.
- Educational bootloader, ADB/Fastboot and Magisk guidance with official project links.
- Play Integrity guidance focused on legitimate certification and stock software; no spoofing or bypass.
- Screenshot picker and text-based diagnostic report sharing. The selected image is currently only selected locally; no OCR or AI analysis service is connected.
- GitHub latest-release lookup and APK download through Android Download Manager.

## Not yet complete / must not be advertised as complete
- AI/OCR analysis of screenshots. This requires a configured inference provider and a protected server-side API key; never put provider keys in this public repository.
- Model/build-specific firmware matching, checksum verification and safe download catalogue. No firmware binaries are bundled or served by this app.
- Automated bootloader unlocking, rooting, flashing or repair. These operations are device-specific and intentionally remain user-guided only.
- End-to-end APK update installation flow and upgrade testing across Android versions.
- Release signing, reproducible release build, device testing and Play Store readiness.

## Release safety checklist
1. Confirm the exact manufacturer, model number, region and build before recommending firmware.
2. Link to manufacturer-hosted downloads only; verify published checksums/signatures where available.
3. Explain data loss, warranty and security consequences before bootloader unlock, reset or flashing.
4. Never provide attestation spoofing or security-bypass instructions.
5. Test install, update, rollback and permission flows on physical devices before publishing.

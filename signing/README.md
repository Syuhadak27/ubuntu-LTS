# Release signing

Every Ubuntu LTS APK on the [releases page](https://github.com/Syuhadak27/ubuntu-LTS/releases) is signed with the key in this directory. Android only installs an update if it is signed by the same key as the installed app, so this key decides who can update Ubuntu LTS.

## The key

| | |
|---|---|
| Keystore | `signing/ubuntu-lts-release.keystore` (PKCS#12) |
| Alias | `ubuntu-lts` |
| Passwords | `signing/keystore.properties` |
| SHA-256 fingerprint | `E3:30:2D:87:2C:22:05:43:1F:56:09:50:54:65:D2:D4:D9:AD:1E:1C:9D:FB:16:9F:57:76:3A:FA:7A:FF:21:65` |

The keystore and its passwords are committed to this repository on purpose: the app is self-distributed and the GitHub Actions build signs the release without any repository secret. **This also means that anybody who can write to this repository can sign an update that installed copies accept.** Keep that in mind before giving anybody access, and keep an offline copy of the key: losing it means no further updates can be published.

## How to verify a download

```bash
apksigner verify --verbose --print-certs Ubuntu-LTS-arm64-v8a-signed.apk
```

The `V3.0 Signer` certificate SHA-256 must be the fingerprint above, and both the v2 and v3 schemes must report `true`.

Every release also has `SHA256SUMS.txt`:

```bash
sha256sum -c SHA256SUMS.txt --ignore-missing
```

## Built from this source, not on someone's laptop

The APKs of a release are built and signed by the [release workflow](../.github/workflows/build-release.yml) on GitHub's servers, from the pushed commit, and GitHub records that as a signed build attestation. With the [GitHub CLI](https://cli.github.com):

```bash
gh attestation verify Ubuntu-LTS-arm64-v8a-signed.apk --repo Syuhadak27/ubuntu-LTS
```

It prints the workflow, the commit and the run that produced the file. If the file was changed after the build, or built anywhere else, it fails.

## For maintainers

`app/build.gradle.kts` reads `signing/keystore.properties` (and lets `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS` and `RELEASE_KEY_PASSWORD` override it). A normal `./gradlew assembleRelease` therefore produces a signed APK. `workflow_dispatch` with `dry_run` builds, signs and verifies without publishing anything.

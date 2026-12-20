<p align="center">
  <img src="docs/icon.png" width="96" alt="Ubuntu LTS icon" />
</p>

<h1 align="center">Ubuntu LTS</h1>

<p align="center">
  <b>Real Ubuntu on your Android phone. No root needed.</b>
</p>

<p align="center">
  <a href="https://github.com/Syuhadak27/ubuntu-LTS/releases/latest"><img src="https://img.shields.io/github/v/release/Syuhadak27/ubuntu-LTS?style=for-the-badge&color=89b4fa&labelColor=1e1e2e" alt="Latest release" /></a>
  <a href="https://github.com/Syuhadak27/ubuntu-LTS/releases"><img src="https://img.shields.io/github/downloads/Syuhadak27/ubuntu-LTS/total?style=for-the-badge&color=a6e3a1&labelColor=1e1e2e" alt="Downloads" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-Apache%202.0-f9e2af?style=for-the-badge&labelColor=1e1e2e" alt="Apache 2.0" /></a>
</p>

---

## What is Ubuntu LTS?

Ubuntu LTS is a terminal app for Android. It puts **Ubuntu 26.04 LTS** on your phone, so you can use the same commands and programs as on a Linux computer.

- You install programs with `apt`, just like on Ubuntu.
- Programs run at the full speed of your phone.
- You do **not** need root. You do **not** need a computer.

## Ready to use after installing

The Ubuntu system that ships inside the APK already includes:

| Tool | Command |
|---|---|
| Python 3 (with pip and venv) | `python3` |
| Flask | `flask` / `python3 -m flask` |
| Git | `git` |
| curl | `curl` |
| Cloudflare Tunnel | `cloudflared` |

OpenCode is not bundled (its binary is about 265 MB). Install it yourself with:

```bash
curl -fsSL https://opencode.ai/v2/install | bash
```

So a fresh install can run a Flask app, clone a repository or open a Cloudflare tunnel without installing anything first.

## How is it different from other Linux apps?

Most apps that put Linux on a phone use a tool called **PRoot**. PRoot stands between every program and Android and checks each thing the program does. That works, but it makes programs slow.

**Ubuntu LTS does not use PRoot.** It also does not use a virtual machine or an emulator. Ubuntu's programs run directly on your phone's processor, like Android's own apps. A small library inside the app only fixes the few things that are different on Android, such as where files are kept.

## Install

1. Download **`Ubuntu-LTS-arm64-v8a-signed.apk`** from the
   [latest release](https://github.com/Syuhadak27/ubuntu-LTS/releases/latest).
2. Open the file on your phone and allow the install.
3. Open Ubuntu LTS. The first start takes a minute while Ubuntu is set up.

You need **Android 7.0 or newer**.

## First steps

```bash
sudo apt update                 # refresh the package list
python3 -m flask --version      # Flask is already installed
git clone https://github.com/Syuhadak27/ubuntu-LTS
cloudflared --version
curl -fsSL https://opencode.ai/v2/install | bash   # OpenCode, optional
cd /sdcard/Download             # your phone's Download folder
```

Want a desktop with windows and a web browser? Open the menu and tap **Desktop**.

## What can I do with it?

- Write code: Python, Node.js, C, C++, Rust, Go, Java
- Use `git` and work on your projects
- Run small servers and bots (Flask, nginx, Redis, a Telegram bot)
- Expose a local service with `cloudflared tunnel`
- Connect from your computer with SSH (`cortex-sshd`)
- Use your phone from scripts: notifications, clipboard, battery, vibration (`cortex-api`)

## Good to know

- **Is it safe?** Yes. Ubuntu LTS is a normal app. It cannot change Android or other apps.
  Uninstalling it removes everything it installed.
- **Your phone's files** are in `/sdcard`, after you allow storage access.
  Be careful: commands can delete files there.
- **What does not work:** Docker, `systemd`, and anything that needs real root access to the
  phone's system.
- **`pip install` refuses?** That is Ubuntu's rule. Use `sudo apt install python3-NAME`
  or `python3 -m venv`.

## Build

The APK is built by [GitHub Actions](.github/workflows/build-release.yml). Locally, with an Android SDK and JDK 17:

```bash
./gradlew assembleRelease
```

The release keystore is in `signing/` (see [signing/README.md](signing/README.md)).

## Help

- Found a problem? Go to **Settings > Send a bug report** in the app, then open an
  [issue](https://github.com/Syuhadak27/ubuntu-LTS/issues) and attach the file.
- Questions: [Telegram](https://t.me/ratzgn)
- How it works inside, in detail: [technical README](docs/TECHNICAL.md)
- What changed in each version: [CHANGELOG](CHANGELOG.md)

---

<p align="center">
  Apache License 2.0 · Based on <a href="https://github.com/ssfuisu/cortex">Cortex Terminal</a>
</p>

# Mohsin AI Hub

Personal AI tools dashboard and Android app source.

## Web App (PWA)
The web app is available from the repository root. The GitHub Pages workflow deploys it on every push to `main`.

After enabling GitHub Pages, open:
`https://mozumderadnan786-netizen.github.io/-Mohsin-AI-Hub/`

On Android Chrome, open the site menu and choose **Add to Home screen** to install it as a web app.

## Fiverr Assistant workspace
A separate private seller-workspace module is maintained at:
`/fiverr-assistant/`

Source: [Fiverr Assistant](./fiverr-assistant/)
Setup and backend requirements: [Fiverr Assistant setup](./fiverr-assistant/SETUP.md)

This module stores private user-owned records in Supabase and produces AI drafts for human review. It does not automate Fiverr messages or scrape the Fiverr website. AI-provider and Google OAuth secrets must be configured server-side; never commit secrets.

## Android APK
The Android project is in the repository root. GitHub Actions builds a debug APK on every push to `main` or via manual workflow dispatch.

Open **Actions → Build Mohsin AI Hub APK → Artifacts** to download `Mohsin-AI-Hub-APK` after a successful run.

This app opens official AI provider websites. It does not include or unlock paid subscriptions.

Android app assets are synchronized with the current web app interface.

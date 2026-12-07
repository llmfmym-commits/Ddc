# Ninja Adventure — Android prototype

A Java + LibGDX landscape platformer prototype.

## Included in this first APK
- Android launcher activity, landscape orientation
- Keyboard and on-screen touch controls
- Running, jumping, gravity, basic ground collision and a short action animation
- Four themed zones: forest, cave, snowy mountain and volcanic fortress
- Simple camera-follow, platforms, HUD and collectible counter

## Build and download
Every push to branch `ninja-game-apk` starts GitHub Actions.
Open the **Actions** tab, choose the successful **Build Ninja Adventure APK** run, and download the artifact named `ninja-adventure-debug-apk`. The artifact contains `app-debug.apk` and is retained for 30 days.

## Current limitations
This is a playable technical prototype, not the finished game. The present character and environments are placeholder shapes. The previously prepared detailed backgrounds, terrain, bridges, props and character artwork have not yet been imported into this Android project. Enemy logic, polished animation cycles, sound, saved progress and store signing are also not included yet.

The APK produced by this workflow is a debug build for testing. Do not publish it as a production release.

No email password, API key, signing key or other secret belongs in the source files. Email delivery is separate from APK compilation.

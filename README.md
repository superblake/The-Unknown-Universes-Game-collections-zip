# The Unknown Universes

An interactive multiverse game collection, UnknownOS shell, 2.5D Arena combat engine, Blender-style skeletal rigging and animation studio, custom perks and powers armory, and portable web package exporter.

---

## Features

- **2.5D Survival Arena & Defense:** Dynamic arena combat with zombie hordes, boss waves, drone swarms, defense turrets, and automated vacuum bots.
- **Destiny Spiritual Remake & Robot Ghost Companion:** Orbiting Little Light Robot Ghost with customizable Shells (Generalist, Tachyon-4, Kill-Tracker, Traveler's Chosen), light regeneration, radar scanning, and Destiny Guardian armory.
- **Armory & Customization:** Deep character customization with real-life creator gear, iconic superhero suits (Batman, Spider-Man, Starkiller, Iron Man, Zombies Primis), weapons, and wonder weapons.
- **Smooth Match Progression:** Steep, satisfying in-game XP curve with non-blocking bottom draft choices and optional auto-popup toggle.
- **Automated GitHub Actions CI/CD:** Ready-to-go Android APK build workflow in `.github/workflows/build-apk.yml`.

---

## Building the Android APK on GitHub

When pushed to GitHub, the repository includes a built-in GitHub Actions workflow (`.github/workflows/build-apk.yml`) that:
1. Sets up JDK 21 and the Android SDK.
2. Restores signing keystores and dependencies via `scripts/setup_keystore.sh`.
3. Compiles the debug APK (`app-debug.apk`).
4. Automatically publishes the APK to GitHub Releases under the `latest-apk` tag and stores it in workflow artifacts.

To manually trigger a build:
1. Navigate to the **Actions** tab in your GitHub repository.
2. Select **Build Android APK**.
3. Click **Run workflow**.

---

## Local Development

```bash
# Clone the repository
git clone https://github.com/<your-username>/<your-repo-name>.git
cd <your-repo-name>

# Build the debug APK with Gradle
gradle assembleDebug
# or run the unit tests
gradle testDebugUnitTest
```

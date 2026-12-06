# Orihon website APK

The Xolver direct download is an Android 8.0+ build with 366 candidate Edition
folds. It is separate from the planned paid Google Play edition. Artwork
approval, the production Prelude, launch translations and physical-device
acceptance remain open. See [release gates](RELEASE_GATES.md).

## Build a website update

Use the existing local `.signing/website.p12` and `.signing/website.password`
in this checkout. They are ignored by Git. The PKCS#12 alias is `orihon-website`.
Keep both files private and backed up together. Reuse this signing key and
the `com.orihon.app.website` package ID for updates to the website edition.
If either signing file is missing, restore it from backup before building an
update. A new key cannot update existing installations under the same ID.

Use the audited full candidate pack described in
[Artwork review](ARTWORK_REVIEW.md#assemble-the-private-artwork-review-apk).
From the repository root on Windows with JDK 17:

```powershell
.\gradlew.bat :app:assembleWebsite '-Porihon.websiteApk=true' '-Porihon.artworkReviewDir=build/artwork-audit/assembly-check'
```

The APK is in `app/build/outputs/apk/website/`. Increase `versionCode` and
`versionName` for a new release. Verify the shipped APK with `apksigner` and
check its manifest, assets and SHA-256. Use `Orihon-{version}-android-universal-signed.apk`
on the matching GitHub release tag. Xolver discovers the asset in `DecoyINDIA/orihon`.
The website workflow is separate from Gradle's Google Play `release` build.

## Version 0.1.1 evidence

The renderer now uses the authored fold and study plate colours. Rice Paper
is the light fallback, and the wallpaper uses neutral grain and shadows.
On an offline Android 16 emulator, updating 0.1.0 in place preserved the
installation date, the Year Book entry and the existing Home live wallpaper
assignment. The same December 6 fold, Torch Ginger, showed red petals and
green leaves on Home, Today, Settings, in the Year Book thumbnail and in the
weekly share chooser preview. Before and after captures are retained locally
in `build/artwork-colour-check/`.

The 24 app JVM tests and 59 core JVM tests passed. The app tests include
native graphics checks for two distinct subject colours, the original study
plate colours under neutral grain, and 4,320 reference clock frames. Android
lint completed with zero errors. All 1,098 candidate art files matched the
0.1.0 APK and the staged pack by SHA-256. `apksigner` verified the v2 signature
against the original website certificate. The APK retains all four ABIs and
the API 26 minimum.

- APK size: 319,073,395 bytes
- APK SHA-256: `0f4436ab4319922cdbc886ae3d15bf34ef143428569ceac3cf3c2582e7671af5`

The signed APK was published as [v0.1.1](https://github.com/DecoyINDIA/orihon/releases/tag/v0.1.1)
from `6a7f310`. The public download matched the verified SHA-256. The [Xolver
Install section](https://xolver.in/products/orihon/#install) showed 0.1.1 and
the matching checksum in fresh desktop and emulated Android browser sessions.
The [catalog refresh](https://github.com/DecoyINDIA/xolver.com/actions/runs/47673915156)
also updated the deployed snapshot. Both sessions still showed the new APK
with the GitHub API unavailable.

## Version 0.1.0 evidence

The website build completed on 6 December 2026 with JDK 17. `apksigner`
verified the APK Signature Scheme v2 signature against the local website key.
The manifest declares API 26 as the minimum, and the APK contains ARM and x86
libraries in both 32-bit and 64-bit variants. All 1,098 packaged candidate art
files matched the staged pack by SHA-256. No new app installation or device
testing was performed for this website build.

- APK size: 319,073,399 bytes
- APK SHA-256: `2e81427dadeb3968707e3bc8f62be9bf7a0faa715207962b802e43661f91c637`
- Website certificate SHA-256: `8689828cc924fe71e29ee28ae8e33b7350876768d171fcf0685ec34bde6ccea6`

For help, see [Orihon support](SUPPORT.md). Powered by solver.

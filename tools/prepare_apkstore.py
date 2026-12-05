#!/usr/bin/env python3
from pathlib import Path
import re
import shutil

ROOT = Path.cwd()

def read_text(path):
    try:
        return path.read_text(encoding="utf-8")
    except (UnicodeDecodeError, OSError):
        return None

def replace_text_everywhere():
    replacements = [
        ("com.looker.droidify", "com.avolu.apkstore"),
        ("com/looker/droidify", "com/avolu/apkstore"),
        ("DroidifyDatabase", "ApkStoreDatabase"),
        ("DroidifyTheme", "ApkStoreTheme"),
        ("Droid-ify", "ApkStore"),
        ("Droidify", "ApkStore"),
        ("droidify", "apkstore"),
        ("https://github.com/ApkStore/client", "https://github.com/AvoluProject/ApkStore"),
        ("https://apkstore.eu.org", "https://github.com/AvoluProject/ApkStore"),
        ("https://apkstore.app", "https://github.com/AvoluProject/ApkStore"),
    ]
    for path in ROOT.rglob("*"):
        if not path.is_file() or ".git" in path.parts or ".github" in path.parts or path == ROOT / "tools/prepare_apkstore.py" or path.name == "LICENSE":
            continue
        content = read_text(path)
        if content is None:
            continue
        updated = content
        for old, new in replacements:
            updated = updated.replace(old, new)
        if updated != content:
            path.write_text(updated, encoding="utf-8")

def rename_package_directories():
    for old_name, new_name in (("looker", "avolu"), ("droidify", "apkstore")):
        for path in sorted(
            [p for p in ROOT.rglob(old_name) if p.is_dir()],
            key=lambda p: len(p.parts),
        ):
            target = path.with_name(new_name)
            target.parent.mkdir(parents=True, exist_ok=True)
            if target.exists():
                raise RuntimeError(f"Refusing to merge package directory: {target}")
            path.rename(target)

    for old_name, new_name in (
        ("Droidify.kt", "ApkStore.kt"),
        ("DroidifyDatabase.kt", "ApkStoreDatabase.kt"),
    ):
        for path in list(ROOT.rglob(old_name)):
            path.rename(path.with_name(new_name))

    for path in list(ROOT.rglob("*DroidifyDatabase*")):
        path.rename(path.with_name(path.name.replace("DroidifyDatabase", "ApkStoreDatabase")))

    for path in list(ROOT.rglob("*")):
        if "com.looker.droidify" in path.name:
            path.rename(path.with_name(path.name.replace(
                "com.looker.droidify", "com.avolu.apkstore"
            )))

def patch_manifest():
    path = ROOT / "app/src/main/AndroidManifest.xml"
    xml = path.read_text(encoding="utf-8")
    for block in re.findall(r"<intent-filter\b[\s\S]*?</intent-filter>", xml):
        if (
            "apkstore.eu.org" in block
            or "apkstore.app" in block
            or (
                "android.intent.action.MAIN" in block
                and "android.intent.category.LAUNCHER" in block
            )
        ):
            xml = xml.replace(block, "", 1)

    launcher = """
        <activity
            android:name=".compose.MainComposeActivity"
            android:exported="true"
            android:launchMode="singleTop"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
                <category android:name="android.intent.category.LEANBACK_LAUNCHER" />
            </intent-filter>
        </activity>
"""
    if ".compose.MainComposeActivity" not in xml:
        xml = xml.replace("        <service", launcher + "\n        <service", 1)
    path.write_text(xml, encoding="utf-8")

def patch_gradle():
    path = ROOT / "app/build.gradle.kts"
    text = path.read_text(encoding="utf-8")
    text = re.sub(r'(?m)^\s*namespace\s*=\s*"[^"]+"',
                  '    namespace = "com.avolu.apkstore"', text, count=1)
    text = re.sub(r'(?m)^\s*applicationId\s*=\s*"[^"]+"',
                  '        applicationId = "com.avolu.apkstore"', text, count=1)
    text = re.sub(r'(?m)^\s*versionName\s*=\s*"[^"]+"',
                  '        versionName = "1.0.0-alpha.1"', text, count=1)
    text = re.sub(r'(?m)^\s*versionCode\s*=\s*\d+',
                  '        versionCode = 1', text, count=1)
    text = re.sub(
        r"compileSdk\s*\{\s*version\s*=\s*release\(37\)\s*\{\s*minorApiLevel\s*=\s*1\s*\}\s*\}",
        "compileSdk = 36",
        text,
    )
    path.write_text(text, encoding="utf-8")

    path = ROOT / "settings.gradle.kts"
    if path.exists():
        text = path.read_text(encoding="utf-8").replace(
            'rootProject.name = "Droid-ify"', 'rootProject.name = "ApkStore"'
        )
        path.write_text(text, encoding="utf-8")

    path = ROOT / "gradle.properties"
    if path.exists():
        text = path.read_text(encoding="utf-8").replace("-Xmx6g", "-Xmx4g")
        path.write_text(text, encoding="utf-8")

def patch_colors():
    values = {
        "primaryLight": "0xFF007AFF", "onPrimaryLight": "0xFFFFFFFF",
        "primaryContainerLight": "0xFFDCEBFF", "onPrimaryContainerLight": "0xFF001D36",
        "secondaryLight": "0xFF596579", "onSecondaryLight": "0xFFFFFFFF",
        "secondaryContainerLight": "0xFFE3EAF4", "onSecondaryContainerLight": "0xFF162033",
        "tertiaryLight": "0xFF6254B8", "onTertiaryLight": "0xFFFFFFFF",
        "tertiaryContainerLight": "0xFFE9E4FF", "onTertiaryContainerLight": "0xFF21145E",
        "backgroundLight": "0xFFF5F5F7", "onBackgroundLight": "0xFF1C1C1E",
        "surfaceLight": "0xFFFFFFFF", "onSurfaceLight": "0xFF1C1C1E",
        "surfaceVariantLight": "0xFFE5E5EA", "onSurfaceVariantLight": "0xFF55555A",
        "outlineLight": "0xFF8E8E93", "outlineVariantLight": "0xFFC7C7CC",
        "surfaceDimLight": "0xFFD1D1D6", "surfaceBrightLight": "0xFFFFFFFF",
        "surfaceContainerLowestLight": "0xFFFFFFFF", "surfaceContainerLowLight": "0xFFF8F8FA",
        "surfaceContainerLight": "0xFFF0F0F3", "surfaceContainerHighLight": "0xFFEAEAEE",
        "surfaceContainerHighestLight": "0xFFE2E2E7",
        "primaryDark": "0xFF0A84FF", "onPrimaryDark": "0xFFFFFFFF",
        "primaryContainerDark": "0xFF004A8F", "onPrimaryContainerDark": "0xFFDCEBFF",
        "secondaryDark": "0xFFA7B3C4", "onSecondaryDark": "0xFF1B2533",
        "secondaryContainerDark": "0xFF333E4F", "onSecondaryContainerDark": "0xFFE3EAF4",
        "tertiaryDark": "0xFFB7AAFF", "onTertiaryDark": "0xFF2A205E",
        "tertiaryContainerDark": "0xFF443B7A", "onTertiaryContainerDark": "0xFFE9E4FF",
        "backgroundDark": "0xFF111114", "onBackgroundDark": "0xFFF5F5F7",
        "surfaceDark": "0xFF1C1C1E", "onSurfaceDark": "0xFFF5F5F7",
        "surfaceVariantDark": "0xFF29292E", "onSurfaceVariantDark": "0xFFBFC0C5",
        "outlineDark": "0xFF8E8E93", "outlineVariantDark": "0xFF44444A",
        "surfaceDimDark": "0xFF111114", "surfaceBrightDark": "0xFF3A3A3F",
        "surfaceContainerLowestDark": "0xFF08080A", "surfaceContainerLowDark": "0xFF18181B",
        "surfaceContainerDark": "0xFF202024", "surfaceContainerHighDark": "0xFF29292E",
        "surfaceContainerHighestDark": "0xFF333338",
    }
    path = ROOT / "app/src/main/kotlin/com/avolu/apkstore/compose/theme/Color.kt"
    text = path.read_text(encoding="utf-8")
    for name, value in values.items():
        text, count = re.subn(
            rf"(?m)^(val {re.escape(name)}\s*=\s*Color\()[^)]*(\))",
            rf"\g<1>{value}\2", text, count=1,
        )
        if count != 1:
            raise RuntimeError(f"Missing Compose color token: {name}")
    path.write_text(text, encoding="utf-8")

    xml_path = ROOT / "app/src/main/res/values/colors.xml"
    if xml_path.exists():
        xml = xml_path.read_text(encoding="utf-8")
        xml_colors = {
            "md_theme_l_primary": "#007AFF",
            "md_theme_l_primaryContainer": "#DCEBFF",
            "md_theme_l_onPrimaryContainer": "#001D36",
            "md_theme_l_secondary": "#596579",
            "md_theme_l_secondaryContainer": "#E3EAF4",
            "md_theme_l_onSecondaryContainer": "#162033",
            "md_theme_l_tertiary": "#6254B8",
            "md_theme_l_tertiaryContainer": "#E9E4FF",
            "md_theme_l_background": "#F5F5F7",
            "md_theme_l_onBackground": "#1C1C1E",
            "md_theme_l_surface": "#FFFFFF",
            "md_theme_l_onSurface": "#1C1C1E",
            "md_theme_l_surfaceVariant": "#E5E5EA",
            "md_theme_l_onSurfaceVariant": "#55555A",
            "md_theme_l_outline": "#8E8E93",
            "md_theme_d_primary": "#0A84FF",
            "md_theme_d_onPrimary": "#FFFFFF",
            "md_theme_d_primaryContainer": "#004A8F",
            "md_theme_d_onPrimaryContainer": "#DCEBFF",
            "md_theme_d_secondary": "#A7B3C4",
            "md_theme_d_secondaryContainer": "#333E4F",
            "md_theme_d_background": "#111114",
            "md_theme_d_onBackground": "#F5F5F7",
            "md_theme_d_surface": "#1C1C1E",
            "md_theme_d_onSurface": "#F5F5F7",
            "md_theme_d_surfaceVariant": "#29292E",
            "md_theme_d_onSurfaceVariant": "#BFC0C5",
            "md_theme_d_outline": "#8E8E93",
        }
        for name, value in xml_colors.items():
            xml, count = re.subn(
                rf'(<color\s+name="{re.escape(name)}">)[^<]*(</color>)',
                rf"\g<1>{value}\2", xml, count=1,
            )
            if count != 1:
                raise RuntimeError(f"Missing XML color token: {name}")
        xml_path.write_text(xml, encoding="utf-8")

    bg = ROOT / "app/src/main/res/values/ic_launcher_background.xml"
    if bg.exists():
        bg.write_text(
            '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n'
            '    <color name="ic_launcher_background">#0A84FF</color>\n'
            '</resources>\n',
            encoding="utf-8",
        )

def install_apkstore_ui():
    pkg = ROOT / "app/src/main/kotlin/com/avolu/apkstore"
    mappings = {
        "MainComposeActivity.kt": pkg / "compose/MainComposeActivity.kt",
        "AppListNavigation.kt": pkg / "compose/appList/navigation/AppListNavigation.kt",
        "AppListScreen.kt": pkg / "compose/appList/AppListScreen.kt",
        "AppDetailScreen.kt": pkg / "compose/appDetail/AppDetailScreen.kt",
        "AppDetailViewModel.kt": pkg / "compose/appDetail/AppDetailViewModel.kt",
    }
    for source_name, target in mappings.items():
        source = ROOT / "bootstrap" / source_name
        if not source.exists():
            raise RuntimeError(f"Missing ApkStore UI source: {source}")
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(source, target)

    for name in ("ic_launcher_foreground.xml", "ic_launcher_monochrome.xml"):
        shutil.copy2(
            ROOT / "bootstrap" / name,
            ROOT / "app/src/main/res/drawable" / name,
        )
    shutil.rmtree(ROOT / "bootstrap", ignore_errors=True)

def write_project_docs():
    (ROOT / "README.md").write_text("""# ApkStore

**Discover great Android apps. Keep your freedom to choose.**

ApkStore is an independent open-source Android app discovery and installation client. It brings an editorial, App Store-inspired browsing experience to the open Android ecosystem while retaining support for F-Droid-compatible repositories.

## Product experience

- **Today** — editorial discovery and featured apps from enabled repositories.
- **Apps** — browse the full catalog and filter by category.
- **Games** — explore games and game-focused categories available in your sources.
- **Arcade** — a dedicated discovery surface for open-source apps and experiments.
- **Search** — search the synced catalog by app name, summary, or package identifier.
- **App pages** — artwork, screenshots, descriptions, release information, developer links, versions, and wishlist.
- **Installation and updates** — powered by the retained Android package installation pipeline.
- **Repository management** — add, enable, sync, and manage trusted F-Droid-compatible sources.

## Build

    ./gradlew :app:assembleDebug

The debug APK is produced at app/build/outputs/apk/debug/.

## Upstream and license

ApkStore is an independent downstream project based on the GPL-3.0-or-later Droid-ify codebase. Original copyright and license notices are retained. See NOTICE.md and LICENSE.

ApkStore is not affiliated with Apple, Google, F-Droid, or the upstream Droid-ify maintainers.
""", encoding="utf-8")

    (ROOT / "NOTICE.md").write_text("""# Notices

ApkStore is an independent downstream project based on the open-source Droid-ify Android client.

The upstream project was authored by LooKeR and contributors and is distributed under GNU General Public License v3.0 or later (GPL-3.0-or-later). The original license text and copyright notices are retained in this repository's LICENSE file and applicable source headers.

ApkStore adds a separate product identity, App Store-inspired discovery interface, and downstream modifications. It is not an official Droid-ify build and is not affiliated with Apple, Google, F-Droid, or the upstream maintainers.

Upstream source: https://github.com/Droid-ify/client
This downstream project: https://github.com/AvoluProject/ApkStore
""", encoding="utf-8")

    contributing = ROOT / "CONTRIBUTING.md"
    if contributing.exists():
        contributing.write_text("""# Contributing to ApkStore

Thanks for helping improve ApkStore.

## Development

- Use Android Studio with JDK 21 or a compatible Gradle environment.
- Build with ./gradlew :app:assembleDebug.
- Keep the minimum Android version and low-memory device experience in mind.
- Preserve repository verification, package compatibility checks, and installation safety.
- Do not remove upstream license headers or attribution.

## Project

ApkStore is an independent downstream project. Submit changes and issues at:
https://github.com/AvoluProject/ApkStore

See NOTICE.md and LICENSE for upstream attribution and license terms.
""", encoding="utf-8")

def validate_identity():
    forbidden = []
    for path in ROOT.rglob("*"):
        if not path.is_file() or ".git" in path.parts or ".github" in path.parts or path == ROOT / "tools/prepare_apkstore.py" or path.name == "LICENSE":
            continue
        content = read_text(path)
        if content is None:
            continue
        if "com.looker.droidify" in content or "com/looker/droidify" in content:
            forbidden.append(str(path))
        if "droidify.eu.org" in content or "droidify.app" in content:
            forbidden.append(str(path))
    if forbidden:
        raise RuntimeError("Old app identity remains in: " + ", ".join(forbidden[:20]))

def main():
    replace_text_everywhere()
    rename_package_directories()
    patch_manifest()
    patch_gradle()
    patch_colors()
    install_apkstore_ui()
    write_project_docs()
    validate_identity()
    print("ApkStore source import and rebrand preparation complete.")

if __name__ == "__main__":
    main()

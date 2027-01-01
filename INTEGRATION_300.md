# M3 Studio 300 Pack — Drop-in Integration for `M3 FOR GALAXY`

Unzip inside `~/M3WidgetStudio`:
```bash
cd ~/M3WidgetStudio && unzip -o /sdcard/Download/m3-studio-300-pack.zip
```

Then register the 3 live widget providers inside `<application>` in `app/src/main/AndroidManifest.xml`:
```xml
<receiver
    android:name=".studio300.M3StudioSquareWidget"
    android:exported="true"
    android:label="M3 Studio 300 (Square)">
    <intent-filter>
        <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
    </intent-filter>
    <meta-data
        android:name="android.appwidget.provider"
        android:resource="@xml/m3_studio_square_info" />
</receiver>

<receiver
    android:name=".studio300.M3StudioWideWidget"
    android:exported="true"
    android:label="M3 Studio 300 (Wide)">
    <intent-filter>
        <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
    </intent-filter>
    <meta-data
        android:name="android.appwidget.provider"
        android:resource="@xml/m3_studio_wide_info" />
</receiver>

<receiver
    android:name=".studio300.M3StudioTallWidget"
    android:exported="true"
    android:label="M3 Studio 300 (Tall)">
    <intent-filter>
        <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
    </intent-filter>
    <meta-data
        android:name="android.appwidget.provider"
        android:resource="@xml/m3_studio_tall_info" />
</receiver>
```

Bump `versionCode = 14` and `versionName = "1.1.0"` in `app/build.gradle.kts`, then commit & push to trigger GitHub Actions!

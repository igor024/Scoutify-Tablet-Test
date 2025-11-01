# FRC Scoutify - Quick Start Guide

## Building and Running the App

### Option 1: Using Android Studio (Recommended)
1. Open Android Studio
2. Select "Open" and navigate to this project folder
3. Wait for Gradle sync to complete
4. Click the green "Run" button (▶️)
5. Select your device or emulator

### Option 2: Command Line
```bash
# Build the app
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug

# Or generate APK file
./gradlew assembleDebug
# APK will be at: app/build/outputs/apk/debug/app-debug.apk
```

## First Launch

1. **Login Screen**
   - Enter any username (e.g., "Scout1")
   - Enter your team number (e.g., "695")
   - Check "Remember Me"
   - Tap "Login"

2. **Home Screen**
   - View dashboard with match/team counts
   - Tap the "+" button to start scouting

## Quick Workflow

### Scouting a Match
1. Tap "+" (New Scout) button
2. Enter match # and team #
3. Select alliance color (Red/Blue)
4. Fill in data during/after match:
   - **Auto**: Goals scored, mobility
   - **Teleop**: Goals, pickups, defense ratings
   - **Endgame**: Climb status, trap scoring
   - **Post-Match**: Overall rating, notes
5. Tap Save icon → Choose "Complete" or "Draft"

### Viewing Data
- **Home Screen** → "View All Data"
- Tap team header for analytics
- Tap individual match to edit

### Exporting Data
- **Home Screen** → "Export / QR"
- Select format (JSON/CSV)
- Optional: Filter by team
- Tap "Generate QR Code"

## Tips for Events

✅ **Before the Event**
- Fully charge your device
- Test the app with sample data
- Familiarize yourself with the interface
- Consider airplane mode to save battery

✅ **During the Event**
- Use "Draft" saves during matches
- Mark as "Complete" after reviewing
- Export data regularly as backup
- Keep device charged

✅ **QR Code Sharing**
- Works best with < 50 matches
- Filter by team for better results
- JSON is more compact than CSV
- Can scan with another device running the app

## Troubleshooting

**App won't install?**
- Enable "Install from Unknown Sources" in device settings
- Make sure you have enough storage space

**Can't login?**
- Any username/team number works - no validation
- Try different credentials if stuck

**Lost data?**
- Data is stored locally on device
- Export regularly via QR or CSV
- Clear app data in settings to reset

**QR code won't generate?**
- Too much data (try filtering by team)
- Reduce number of matches
- Use JSON instead of CSV

## Key Features at a Glance

| Feature | Location |
|---------|----------|
| New Scout Entry | Home → "+" button |
| View All Matches | Home → "View All Data" |
| Team Analytics | View Data → Tap team header |
| QR Export | Home → "Export / QR" |
| Edit Match | Tap any match card |
| Settings | Home → Menu (⋮) → Settings |
| Logout | Home → Menu (⋮) → Logout |

## Keyboard Shortcuts (Desktop Testing)

- **Tab**: Navigate between fields
- **Enter**: Submit forms
- **Esc**: Close dialogs

## Testing the App

Try these test scenarios:
1. Create a user "TestScout" with team "695"
2. Add 3 matches for team "254"
3. View team 254 analytics
4. Export as QR code
5. Delete all data from settings

## Need Help?

- Check [README.md](README.md) for detailed documentation
- Review database schema for data structure
- Check logcat for error messages
- Create an issue in the repository

---

**Happy Scouting! 🤖**

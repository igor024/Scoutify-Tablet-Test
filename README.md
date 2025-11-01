# FRC Scoutify - Android Scouting App

A comprehensive Android application for collecting and managing robot performance data during FIRST Robotics Competition (FRC) events.

## Features

### Core Functionality
- **Offline-First Architecture**: All data stored locally using Room Database - no internet required
- **User Authentication**: Simple username and team number login with "Remember Me" functionality
- **Match Data Collection**: Comprehensive scouting form covering all game periods
- **Data Management**: View, edit, and delete match entries
- **Team Analytics**: Aggregate statistics and performance analysis for each team
- **QR Code Export**: Generate QR codes for easy data sharing between devices
- **CSV & JSON Export**: Export data in multiple formats

### Match Data Tracked

#### Pre-Match Information
- Match number
- Team number
- Alliance color (Red/Blue)
- Starting position (1-4)
- Robot name (optional)

#### Autonomous Period (15 seconds)
- High/Mid/Low goal scoring
- Mobility bonus tracking
- Notes field

#### Teleoperated Period
- High/Mid/Low goal scoring
- Floor and Human Player pickup tracking
- Defense rating (0-5 scale)
- Was defended rating (0-5 scale)

#### Endgame
- Endgame status (None, Failed, Parked, Climbed, Harmony)
- Trap scoring counter

#### Post-Match
- Overall robot rating (1-5 stars)
- Breakdown/Disabled status
- Fouls and Tech Fouls counters
- Yellow/Red card tracking
- Additional notes field

## Technical Details

### Technology Stack
- **Language**: Kotlin
- **Minimum SDK**: Android 7.0 (API 24)
- **Target SDK**: Android 36
- **Architecture**: MVVM with Repository pattern
- **Database**: Room Database
- **UI Framework**: Jetpack Compose with Material Design 3
- **Navigation**: Jetpack Navigation Compose
- **State Management**: Kotlin Flows and StateFlow
- **QR Code Generation**: ZXing library
- **Data Serialization**: Gson

### Project Structure
```
app/src/main/java/com/frc/scoutify/
├── data/
│   ├── database/
│   │   └── ScoutifyDatabase.kt
│   ├── dao/
│   │   ├── UserDao.kt
│   │   ├── MatchDao.kt
│   │   └── MatchDataDao.kt
│   ├── entities/
│   │   ├── User.kt
│   │   ├── Match.kt
│   │   ├── MatchData.kt
│   │   └── MatchWithData.kt
│   ├── repository/
│   │   └── ScoutifyRepository.kt
│   └── UserPreferences.kt
├── navigation/
│   ├── NavGraph.kt
│   └── Screen.kt
├── ui/
│   ├── components/
│   │   ├── CounterControl.kt
│   │   └── RatingBar.kt
│   ├── screens/
│   │   ├── LoginScreen.kt
│   │   ├── HomeScreen.kt
│   │   ├── ScoutingScreen.kt
│   │   ├── ViewDataScreen.kt
│   │   ├── TeamDetailsScreen.kt
│   │   ├── ExportScreen.kt
│   │   └── SettingsScreen.kt
│   ├── theme/
│   │   ├── Color.kt
│   │   ├── Theme.kt
│   │   └── Type.kt
│   └── viewmodels/
│       ├── AuthViewModel.kt
│       ├── HomeViewModel.kt
│       ├── ScoutingViewModel.kt
│       └── ViewModelFactory.kt
├── utils/
│   ├── QRCodeGenerator.kt
│   └── DataExporter.kt
└── MainActivity.kt
```

## Setup Instructions

### Prerequisites
- Android Studio Ladybug or newer
- JDK 11 or higher
- Android SDK with API 24+

### Building the Project

1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   cd Scoutify-Tablet-Test
   ```

2. **Open in Android Studio**:
   - Launch Android Studio
   - Select "Open an Existing Project"
   - Navigate to the project directory

3. **Sync Gradle**:
   - Android Studio will automatically prompt to sync Gradle
   - Click "Sync Now" and wait for dependencies to download

4. **Build the project**:
   ```bash
   ./gradlew build
   ```

5. **Run on device/emulator**:
   - Connect an Android device or start an emulator
   - Click the "Run" button in Android Studio
   - Or use: `./gradlew installDebug`

### Generating APK

#### Debug APK:
```bash
./gradlew assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk`

#### Release APK:
```bash
./gradlew assembleRelease
```
Output: `app/build/outputs/apk/release/app-release.apk`

## User Guide

### First Time Setup
1. Launch the app
2. Enter your username and team number
3. Check "Remember Me" to stay logged in
4. Tap "Login"

### Scouting a Match
1. From the Home screen, tap the "+" (New Scout) button
2. Fill in pre-match information:
   - Match number
   - Team number being scouted
   - Alliance color
   - Starting position
3. Record autonomous period data
4. Record teleoperated period data
5. Record endgame status
6. Add post-match observations and ratings
7. Tap the Save icon in the top bar
8. Choose "Complete" or "Draft"

### Viewing Data
1. Tap "View All Data" from the Home screen
2. Use the search bar to filter by team or match number
3. Matches are grouped by team
4. Tap on a team header to see detailed analytics
5. Tap on individual matches to edit

### Exporting Data

#### QR Code Export:
1. Navigate to "Export / QR" from the Home screen
2. Choose export format (JSON or CSV)
3. Optionally filter by team
4. Tap "Generate QR Code"
5. Display QR code for scanning by other devices

**Note**: QR codes work best with smaller datasets (< 50 matches). For larger datasets, filter by team or export in chunks.

#### Export Tips:
- JSON format is more compact than CSV
- Filter by team to reduce data size
- Very large datasets (> 100 matches) may be too large for QR codes
- Consider using multiple QR codes for different teams

### Settings
1. Tap the menu icon (⋮) on the Home screen
2. Select "Settings"
3. View user information
4. Delete all data (use with caution!)
5. View app version and information

## Database Schema

### Users Table
| Column | Type | Description |
|--------|------|-------------|
| userId | Long (PK) | Auto-generated user ID |
| username | String | Scout's username |
| teamNumber | String | Scout's team number |
| createdAt | Long | Account creation timestamp |

### Matches Table
| Column | Type | Description |
|--------|------|-------------|
| matchId | Long (PK) | Auto-generated match ID |
| userId | Long (FK) | Reference to user who created entry |
| matchNumber | Int | Match number |
| teamNumberScouted | String | Team being scouted |
| allianceColor | String | Red or Blue |
| startingPosition | Int | Starting position (1-4) |
| robotName | String | Optional robot name |
| timestamp | Long | Entry creation timestamp |
| isComplete | Boolean | Draft or complete status |

### MatchData Table
| Column | Type | Description |
|--------|------|-------------|
| dataId | Long (PK) | Auto-generated data ID |
| matchId | Long (FK) | Reference to match |
| autoHighGoals | Int | Auto high goals |
| autoMidGoals | Int | Auto mid goals |
| autoLowGoals | Int | Auto low goals |
| autoMobility | Boolean | Mobility bonus |
| autoNotes | String | Auto period notes |
| teleopHighGoals | Int | Teleop high goals |
| teleopMidGoals | Int | Teleop mid goals |
| teleopLowGoals | Int | Teleop low goals |
| teleopFloorPickups | Int | Floor pickups |
| teleopHumanPlayerPickups | Int | HP pickups |
| defenseRating | Int | Defense rating (0-5) |
| defendedRating | Int | Was defended rating (0-5) |
| endgameStatus | String | Endgame status |
| trapScoring | Int | Trap scores |
| overallRating | Int | Overall rating (1-5) |
| brokeDown | Boolean | Breakdown occurred |
| disabled | Boolean | Robot disabled |
| fouls | Int | Foul count |
| techFouls | Int | Tech foul count |
| yellowCard | Boolean | Yellow card received |
| redCard | Boolean | Red card received |
| notes | String | Post-match notes |
| photoPath | String | Optional photo path |

## Customization

### Adapting for Different Game Years
The app can be customized for different FRC game years by modifying:

1. **Data Fields**: Update `MatchData.kt` entity with game-specific scoring elements
2. **Scouting Form**: Modify `ScoutingScreen.kt` to reflect new scoring methods
3. **Analytics**: Update queries in `MatchDataDao.kt` for relevant statistics

### Color Scheme
Modify colors in `ui/theme/Color.kt` to customize the app appearance.

## Troubleshooting

### App Won't Build
- Ensure you're using Android Studio Ladybug or newer
- Run `./gradlew clean` then `./gradlew build`
- Check that all SDK packages are installed

### Database Errors
- Clear app data from device settings
- Uninstall and reinstall the app
- Check logcat for specific error messages

### QR Code Too Large
- Reduce the number of matches being exported
- Filter by specific team
- Use JSON format instead of CSV
- Export data in multiple QR codes

## Event Compliance

This app is designed for use in the stands/bleachers during FRC events. Ensure compliance with event rules:
- Do not use on the playing field
- Do not interfere with match operations
- Follow event-specific electronic device policies
- Respect other teams' proprietary information

## Future Enhancements

Potential features for future versions:
- [ ] Bluetooth/WiFi Direct data sharing
- [ ] Pit scouting module
- [ ] Match schedule integration
- [ ] Photo capture and gallery
- [ ] Advanced statistical analysis and charts
- [ ] Cloud backup integration
- [ ] Multi-language support
- [ ] Tablet-optimized layouts

## Contributing

To contribute to this project:
1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly on multiple devices
5. Submit a pull request

## License

This project is intended for educational and competitive use by FRC teams.

## Support

For issues, questions, or feature requests, please create an issue in the repository.

## Acknowledgments

- Built for FIRST Robotics Competition teams
- Uses Material Design 3 guidelines
- QR Code generation powered by ZXing

---

**Version**: 1.0
**Last Updated**: November 2025
**Minimum Android Version**: 7.0 (Nougat)

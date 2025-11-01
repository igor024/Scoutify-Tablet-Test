
# FRC Scouting App Development Prompt

## Project Overview
Create an Android application using Kotlin for collecting and managing game data during FIRST Robotics Competition (FRC) events. The app should serve as a scouting tool that allows team members to record robot performance data during matches and share it efficiently via QR codes.

## Technical Requirements

### Technology Stack
- **Language**: Kotlin
- **Minimum SDK**: Android 7.0 (API 24)
- **Target SDK**: Latest stable Android version
- **Architecture**: MVVM (Model-View-ViewModel) with Repository pattern
- **Database**: Room Database for local data persistence
- **UI Framework**: Jetpack Compose or XML layouts with Material Design 3
- **QR Code Generation**: ZXing (Zebra Crossing) library or similar

## Core Features

### 1. User Authentication & Management
- **Login Screen**:
  - Username and team number input fields
  - Optional password/PIN protection
  - "Remember Me" functionality
  - Offline-first approach (no internet required)
  - Store user sessions locally
  
- **User Profiles**:
  - Display current logged-in user
  - Track which scout collected which data
  - Logout functionality

### 2. Data Collection Interface
- **Pre-Match Information**:
  - Match number
  - Team number being scouted
  - Alliance color (Red/Blue)
  - Starting position
  - Robot name (optional)

- **Autonomous Period** (first 15 seconds):
  - Starting position selector
  - Game piece scoring counters (high/mid/low goals)
  - Mobility points (did robot leave starting zone)
  - Auto notes/comments field

- **Teleoperated Period**:
  - Incremental counters for game pieces scored at different levels
  - Pickup location tracking (floor, human player station, etc.)
  - Cycle time tracking (optional)
  - Defense rating (scale 1-5)
  - Was defended rating (scale 1-5)

- **Endgame**:
  - Climb/parking status (dropdown: No attempt, Failed, Success, etc.)
  - Harmony bonus (if applicable)
  - Trap scoring (if applicable)

- **Post-Match**:
  - Overall robot rating (1-5 stars)
  - Breakdown/disabled status
  - Fouls/yellow cards/red cards
  - Free-form notes section
  - Photo attachment capability (optional)

### 3. Data Management
- **Save Functionality**:
  - Auto-save drafts every 30 seconds
  - Manual save button
  - Confirmation dialog before discarding unsaved data
  - Mark entries as "complete" or "draft"

- **Edit/Modify Data**:
  - View list of all collected match data
  - Filter by team number, match number, or scout name
  - Edit any previously saved entry
  - Version tracking or timestamp for last modification

- **Delete Functionality**:
  - Delete individual entries with confirmation dialog
  - Bulk delete option with multi-select
  - Archive instead of permanent delete (optional)

### 4. QR Code Generation & Data Export
- **QR Code Display**:
  - Generate QR code from selected match data or bulk data
  - Options: Single match, multiple matches, all data from a team, or entire database
  - Display QR code in full-screen mode for easy scanning
  - Adjustable QR code size based on data volume

- **Data Format**:
  - Compress data before encoding (consider JSON with compression)
  - Support for chunking large datasets into multiple QR codes
  - Include metadata (app version, export date, scout name)

- **Additional Export Options**:
  - CSV export to Downloads folder
  - JSON export option
  - Share functionality (via email, messaging apps)

### 5. Data Viewing & Analysis (Basic)
- **Match List View**:
  - Scrollable list of all scouted matches
  - Display key info: match #, team #, scout name, timestamp
  - Sort by match number, team number, or date
  - Search/filter functionality

- **Team Summary View**:
  - Aggregate data for a specific team across all matches
  - Average scores for different game elements
  - Performance trends
  - List of all matches scouted for that team

- **Dashboard** (Optional):
  - Statistics overview (total matches scouted, teams covered, etc.)
  - Recent activity

## User Interface Design

### Navigation Structure
- Bottom navigation or navigation drawer with tabs:
  - Home/Dashboard
  - New Scout Entry
  - View Data
  - Export/QR Code
  - Settings

### Design Principles
- Clean, minimalist interface optimized for quick data entry
- Large, easily tappable buttons and controls
- Clear visual feedback for all actions
- Support for both portrait and landscape orientations
- Dark mode support for low-light environments

### Accessibility
- Adequate color contrast
- Readable font sizes (minimum 14sp for body text)
- Support for TalkBack screen reader
- Haptic feedback for important actions

## Data Structure

### Database Schema
```
Users Table:
- user_id (PK)
- username
- team_number
- created_at

Matches Table:
- match_id (PK)
- user_id (FK)
- match_number
- team_number_scouted
- alliance_color
- timestamp
- is_complete

MatchData Table:
- data_id (PK)
- match_id (FK)
- auto_high_goals
- auto_mid_goals
- auto_low_goals
- auto_mobility
- teleop_high_goals
- teleop_mid_goals
- teleop_low_goals
- endgame_status
- defense_rating
- defended_rating
- breakdown
- overall_rating
- notes
- [additional fields as needed]
```

## Additional Considerations

### Performance
- Optimize for quick data entry (matches last only 2.5 minutes)
- Minimize loading times
- Smooth animations and transitions
- Efficient QR code generation

### Offline Functionality
- App must work without internet connection
- All data stored locally
- Sync capability for future versions (optional)

### Customization
- Allow customization for different game years
- Configurable data fields via settings or JSON config file
- Support for custom scoring elements

### Data Integrity
- Input validation to prevent invalid entries
- Backup functionality (export entire database)
- Import capability to restore backups

## Deliverables
1. Fully functional Android app (.apk)
2. Source code with comments
3. README with setup instructions
4. Basic user guide/documentation

## Optional Enhancements
- Bluetooth/WiFi Direct data sharing between devices
- Pit scouting module (robot specs, dimensions, capabilities)
- Match schedule integration
- Photo gallery for robot images
- Statistical analysis tools (charts, graphs)
- Multi-language support
- Cloud backup integration

---

**Note**: Ensure compliance with FRC event rules regarding electronic devices and data collection. The app should be designed for use in stands/bleachers, not on the playing field.
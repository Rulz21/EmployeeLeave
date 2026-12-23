# Employee Leave Management System

An Android app for managing employee leave. Employees apply for leave and track their balances; admins approve or reject requests and manage employee leave balances.

This project was originally built for a Mobile App Development course. It is now used as the **legacy baseline** for the KK45103 Software Maintenance and Evolution group project, where it is analysed, reverse engineered and evolved under formal configuration management.

---

## Project Modules

1. **Authentication Module (Login / Sign Up / Logout)**: controls system access and separates user roles (Employee and Admin).
2. **Employee Management Module**: manages employee records and leave balances.
3. **Leave Application Module**: lets employees apply for Annual, Sick or Personal leave.
4. **Leave Approval Module**: lets admins approve or reject leave requests.
5. **Leave History & Reporting Module**: shows leave requests, their status and a leave calendar. Employees can cancel a request while it is still pending.

---

## Tech Stack

| Component | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose (Material 3) |
| Navigation | Navigation Compose |
| Database | Room (SQLite) |
| Build system | Gradle 9.4.1 (Kotlin DSL) with version catalog (`gradle/libs.versions.toml`) |
| Android Gradle Plugin | 9.1.1 |
| Java version | JDK 17 |
| SDK | minSdk 24, targetSdk 36, compileSdk 36 |

---

## Requirements

Before you start, install:

- **Android Studio**: a recent stable version that supports **AGP 9.1.1** and **compileSdk 36**. Older versions will fail to sync the project, so update if Gradle sync shows an AGP version error.
- **JDK 17**: the JDK bundled with Android Studio is fine.
- **Android SDK Platform 36**: install via *Android Studio → Settings → Languages & Frameworks → Android SDK*.
- **An emulator or physical device** running Android 7.0 (API 24) or higher.
- **Git**

You do **not** need to install Gradle separately. The Gradle wrapper (`gradlew`) downloads the correct version automatically.

---

## How to Build and Run

### 1. Clone the repository

```bash
git clone https://github.com/Rulz21/EmployeeLeave.git
```

Or in Android Studio: **File → New → Project from Version Control**, then paste the repository URL.

### 2. Open the project

Open the `EmployeeLeave` folder in Android Studio and wait for **Gradle Sync** to finish. The first sync downloads dependencies and may take a few minutes.

### 3. Run the app

Select an emulator or connected device and click **Run ▶** (or press `Shift + F10`).

### Command line (optional)

```bash
# Windows
gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

---

## Test Accounts

| Role | How to log in |
|---|---|
| **Admin** | On a new installation, tap **Sign Up** and select the **Admin** role. Only the first account can be an admin; after that the Admin option is hidden. |
| **Employee** | Tap **Sign Up**, enter a name, email and password, and select the **Employee** role. |

New employees start with these leave balances: **Annual 14 days, Sick 7 days, Personal 3 days**.

> Note: data is stored locally on the device. Uninstalling the app or clearing app data resets all accounts and requests. Upgrading from v1.0 keeps existing data: the database migrates from version 2 to version 3 automatically.

---

## Project Structure

```
app/src/main/java/com/example/employeeleave/
├── MainActivity.kt              # App entry point
├── models/
│   └── models.kt                # Room entities: User, LeaveRequest
├── data/
│   ├── AppDatabase.kt           # Room database + DAOs (UserDao, LeaveRequestDao)
│   └── DatabaseManager.kt       # Data access logic (users, requests, balances)
├── utils/
│   └── HashUtils.kt             # SHA-256 password hashing
└── ui/
    ├── LeaveAppNavigation.kt    # Navigation graph and app state
    ├── screens/
    │   ├── LoginScreen.kt
    │   ├── SignUpScreen.kt
    │   ├── HomeScreen.kt        # Employee dashboard
    │   ├── ApplyLeaveScreen.kt
    │   ├── MyRequestsScreen.kt
    │   ├── CalendarScreen.kt
    │   ├── ProfileScreen.kt
    │   └── AdminScreen.kt       # Admin dashboard (approvals, balances)
    └── theme/                   # Colors, typography, theme
```

---

## Database Schema

Database name: `leave_management_database` (Room, version 3; schema files exported to `app/schemas/`)

**`users`**

| Column | Type | Notes |
|---|---|---|
| email | String | Primary key |
| name | String | |
| password | String | SHA-256 hash |
| role | String | `EMPLOYEE` or `ADMIN` |
| annualBalance | Int | Default 14 |
| sickBalance | Int | Default 7 |
| personalBalance | Int | Default 3 |

**`leave_requests`**

| Column | Type | Notes |
|---|---|---|
| id | Int | Primary key, auto-generated |
| userEmail | String | References `users.email` |
| leaveType | String | Annual Leave / Sick Leave / Personal Leave |
| startDate | String | Format `MMM dd, yyyy` |
| endDate | String | Format `MMM dd, yyyy` |
| status | String | `PENDING`, `APPROVED`, `REJECTED` or `CANCELLED` |
| reason | String | |
| cancelReason | String, nullable | Optional reason given when the employee cancels (added in v3) |
| cancelledAt | Long, nullable | Time of cancellation in epoch milliseconds (added in v3) |

---

## Versioning and Branching

| Tag | Description |
|---|---|
| `v1.0` | Original legacy system (baseline before maintenance) |
| `v2.0` | Evolved system after approved Change Requests |

| Branch | Purpose |
|---|---|
| `main` | Stable, released code only. Changes arrive through reviewed pull requests. |
| `develop` | Integration branch for completed work |
| `feature-*` | New features linked to a Change Request (e.g. `feature-cr001-...`) |
| `refactor-*` / `bugfix-*` | Refactoring or fixes linked to a Change Request |

**Commit convention:** semantic commits that reference the Change Request ID, for example:

```
feat: add leave cancellation for pending requests (CR-001)
fix: remove hard-coded admin login (CR-002)
refactor: move app state into ViewModel (CR-002)
docs: update README build instructions
```

---

## Team

| Role | Member |
|---|---|
| Codebase Custodian & Evolution Governance Architect (project owner, Task 4 lead) | [Mohamad Hairul] |
| Lead Comprehension & Reverse Engineering Analyst (Task 1 & 2 lead) | [Member 2 name] |
| Lead SCM & Change Control Manager (Task 3 lead) | [Member 3 name] |

Course: KK45103 Software Maintenance and Evolution

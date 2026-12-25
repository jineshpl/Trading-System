# Trading System

An Android marketplace where people trade items with each other. Traders list
items, browse and search what others offer, propose one-way or two-way trades
(in person or online, temporary or permanent), agree on meetings and confirm
them. Admins approve items, manage trade limits, freeze accounts that break the
rules, and can undo certain actions.

<p align="center">
  <img src="docs/demo.gif" alt="Demo: signing in, searching items, opening an item and viewing trades" width="300">
</p>

<p align="center"><em>Recorded on an Android emulator in CI: signing in, searching
items, opening an item and the trades list. <a href="docs/demo.mp4">MP4 version</a>.</em></p>

Built as a team project for CSC207 (Software Design) at the University of
Toronto to practise clean architecture, SOLID and design patterns, and
modernized since.

## Features

- **Traders:** sign up, add items for approval, a wishlist, browse and **search
  items** (by name, category or description, optionally only in your home
  city), propose and edit trades, set up and confirm meetings.
- **Swap suggestions:** when an item's owner has something of yours on their
  wishlist, the browse list says so and moves it up. Items you both want from
  each other come first.
- **Your profile:** the three traders you've completed the most trades with, and
  what you traded last.
- **Rules the system enforces:** a weekly trade limit, a cap on incomplete
  trades, and a lend-before-you-borrow ratio; accounts that break them get
  flagged for an admin.
- **Admins:** approve items and new admins, change the limits, freeze and
  unfreeze accounts, and undo selected trader actions (edits, agreements,
  confirmations, removed items) where undoing can't be abused.
- **Account states:** active, inactive, flagged and frozen, each changing what
  a trader can do.
- **Security:** passwords are stored as salted PBKDF2-SHA256 hashes, never in
  plain text.

## Try it

Requirements: Android Studio (or JDK 17 + the Android SDK). Open the project
and run the `app` configuration on an emulator or device (Android 8.0+), or
from the command line:

```sh
./gradlew installDebug
```

The first launch creates sample data. Sign in with one of these accounts:

| Account | Username | Password | What you'll see |
|---|---|---|---|
| Trader | `Trader2` | `Password2` | Browse and search the sample catalogue, ongoing trades |
| Trader (home city Brampton) | `Trader1` | `Password` | Asked whether to show only items near you |
| Flagged trader | `Arjun` | `Password3` | An account an admin may freeze |
| Admin | `Admin` | `Wordpass` | Approvals, limits, frozen accounts, undo |

Or tap **Tutorial** on the sign-in screen for a guided tour without an account.

## Tests

```sh
./gradlew testDebugUnitTest          # JUnit tests for the domain (no device needed)
./gradlew connectedDebugAndroidTest  # Espresso walkthrough on a running emulator/device
./gradlew lintDebug
```

GitHub Actions runs the unit tests, lint and a debug build on every push and
pull request, then runs the Espresso walkthrough on an Android emulator and
records the screen (that recording is the demo above).

## Architecture

```
Activities (Android UI, one per screen)
   │  pass a Bundle of use-case managers between screens
   ▼
Managers (use cases)      TraderManager · ItemManager · TradeManager · MeetingManager · AdminActions
   │
   ▼
Entities (domain model)   Trader · Admin · Item · Trade · Meeting
```

- The domain (`users`, `items`, `trades`, `meetings`) is plain Java with no
  Android dependencies, which is what makes it unit-testable on the JVM.
- `BundleActivity` / `UpdatableBundleActivity` carry the managers between
  screens and refresh them when you come back, so each Activity only touches
  the use cases it needs.
- `ConfigGateway` saves and loads the managers with Java serialization in the
  app's private storage.
- Patterns: a `DialogFactory` (factory method) for the app's dialogs,
  dependency injection of collections into managers, and observer-style
  updates when returning from a screen.

The team's original write-up of design decisions and undo rules is in
[docs/design-decisions.md](docs/design-decisions.md).


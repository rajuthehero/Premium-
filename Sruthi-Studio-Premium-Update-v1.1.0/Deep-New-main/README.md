# Sruthi Studio – Premium UI refresh

This project is an updated UI pass for the existing Kotlin + Jetpack Compose Android app.

## Visual changes in v1.1.0
- Premium dark charcoal / black theme with warm gold accents.
- Updated typography, rounded surfaces, contrast and navigation styling.
- New branded top bar with a camera mark and a cleaner side drawer.
- Dashboard redesigned with business value, received/balance, customer/invoice/event counts, quick actions and upcoming events.
- Launcher icon changed from a plain lens/ring mark to a camera icon; round launcher icon uses the same artwork.

## Existing app modules retained
The project already contained screens/data layers for:
- Dashboard
- Customers and customer details
- Booking calendar
- Payments and payment history
- Invoices and invoice sharing
- Events and suborders
- Expenses
- Reports
- Teams and team assignments
- Equipment and equipment returns
- Checklists
- Settings and backup utilities

This UI refresh keeps those existing source modules and Room entities/DAOs in place. It does not claim that every optional enhancement is already implemented.

## Recommended next feature phase
The following ideas are not represented as complete workflows in this refresh and should be added with proper Room entities, migrations, screens and tests:
- Customer gallery delivery status / share-link tracking
- Staff attendance and salary ledger
- Customer birthday / anniversary reminders
- Automated WhatsApp reminder templates and delivery tracking

## Build
The GitHub Actions workflow in `.github/workflows/build.yml` builds `assembleDebug` with JDK 17 and uploads the APK artifact. Open the repository's Actions tab, run **Build APK**, then download the `Sruthi-Studio-APK` artifact from the completed workflow.

## Important
Before installing over an older app, keep a backup of studio data. Do not uninstall the old app if you need its locally stored Room database. The app package ID remains `com.sruthistudio.manager`.

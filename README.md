# ClearSpend | Personal finance on Android

ClearSpend is an offline budgeting app built with **Kotlin and Jetpack Compose**. Record a purchase and see how much you have left for the month. If you go over a category limit, the dashboard shows the exact amount over budget.

![ClearSpend design concept showing a record purchase, recent transactions and a monthly music budget](docs/portfolio/ClearSpend.png)

[Watch the 25-second Android demo (MP4)](docs/portfolio/ClearSpend-Demo.mp4?raw=true) · [Read the case study (PDF)](docs/portfolio/ClearSpend.pdf) · [Run the Android app](#run-the-android-app)

## Try the music budget

A fresh installation starts with a €120 monthly music budget and €60 already spent. Tap **Add expense**, enter a €35 vinyl record, keep **Music** as the category and save. The dashboard now shows **€25 left**. In the video, tapping **Undo** restores the original €60. To try the over-budget warning instead, edit the saved purchase before undoing it.

| Action | Music spending | Budget status | Account balance |
| --- | ---: | ---: | ---: |
| Start with sample data | €60 | €60 left | €1,319.70 |
| Add the €35 record | €95 | €25 left | €1,284.70 |
| Edit its price to €100 | €160 | €40 over | €1,219.70 |
| Tap **Undo** | €95 | €25 left | €1,284.70 |

Open **Music budget** to see this month's purchases or change the limit. Use **See all** to review older expenses, edit a purchase or delete it. The eye button hides the account balance while keeping category totals and purchases visible.

![Earlier web prototype showing €95 spent and €25 remaining after a €35 record purchase](docs/portfolio/ClearSpend-Details.png)

The video uses a screen recording from a [Compose UI test](https://github.com/ismota1999/ClearSpend/blob/d9644f1c1046a9b4872f22013dda835c1ff1f9ea/app/src/androidTest/java/com/example/clearspend/PortfolioCaptureTest.kt) running the native app on an Android 14 emulator with sample data. The images show the original design concept and web prototype.

## How it works

| Component | Responsibility |
| --- | --- |
| [Compose screens](app/src/main/java/com/example/clearspend/ClearSpendApp.kt) | Dashboard, category details, transaction history, expense editor and animated budget progress. |
| [DashboardViewModel](app/src/main/java/com/example/clearspend/DashboardViewModel.kt) | Exposes UI state through StateFlow, coordinates saves and supports undoing the latest change. |
| [FinanceRules](app/src/main/java/com/example/clearspend/FinanceModels.kt) | Stores amounts in cents, validates input and calculates spending for the current month. |
| [Local storage](app/src/main/java/com/example/clearspend/PreferencesFinanceStore.kt) | Saves expenses and category limits as a JSON snapshot in app-private SharedPreferences. |

This portfolio app uses a sample account with no bank connection. Use fictional data. The balance toggle controls what appears on screen. Saved data is unencrypted, and the visibility setting and undo history reset when the app process restarts.

## Run the Android app

1. Open the repository root in Android Studio and sync Gradle.
2. Install Android SDK Platform 37 if prompted. The [app configuration](app/build.gradle.kts) supports API 23 and later.
3. Run the `app` configuration on an emulator or Android device.

## Tests

The [eight JVM tests](app/src/test/java/com/example/clearspend/DashboardViewModelTest.kt) cover budget calculations, month boundaries, amount validation, privacy state and repository behavior. The [two Compose tests](app/src/androidTest/java/com/example/clearspend/ClearSpendFlowTest.kt) exercise purchase and undo, and hiding and revealing the balance.

Run these from the project root with a device or emulator connected for the second command.

```sh
sh gradlew :app:testDebugUnitTest
sh gradlew :app:connectedDebugAndroidTest
```

On Windows, replace `sh gradlew` with `.\gradlew.bat`.

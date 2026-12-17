# ClearSpend | Personal finance on Android

ClearSpend lets you check recent transactions without revealing your account balance. The **Kotlin and Jetpack Compose** dashboard uses sample data. The artwork also explores a budgeting feature in a separate web prototype.

![ClearSpend design concept showing a record purchase, recent transactions and a monthly music budget](docs/portfolio/ClearSpend.png)

[Watch the budgeting demo (MP4)](docs/portfolio/ClearSpend-Demo.mp4?raw=true) · [Read the case study (PDF)](docs/portfolio/ClearSpend.pdf) · [Run the Android app](#run-the-android-app)

## Android dashboard

Select **Hide balance** to mask the available balance while keeping transaction names, amounts, categories and dates visible. Rotate the device to check that the balance stays hidden. Select **Show balance** to reveal it again.

| Component | Responsibility |
| --- | --- |
| [Dashboard screen](app/src/main/java/com/example/clearspend/MainActivity.kt) | Collects state with `collectAsStateWithLifecycle` and displays the balance card and transaction list. |
| [DashboardViewModel](app/src/main/java/com/example/clearspend/DashboardViewModel.kt) | Exposes a read-only `StateFlow` and updates the visibility flag when the user taps the button. |
| [Transaction repository](app/src/main/java/com/example/clearspend/TransactionRepository.kt) | Supplies [sample transactions](app/src/main/java/com/example/clearspend/SampleTransactions.kt) without a bank connection. |

## Budgeting prototype

Can I afford a €35 record this month? With a €120 music budget and €60 already spent, buying the record leaves **€25**.

![Web prototype showing €95 spent and €25 remaining after a €35 record purchase](docs/portfolio/ClearSpend-Details.png)

The web prototype explores editing and undoing a purchase and recalculating the category budget. Expense entry and category budgets are proposed features for the Android app.

## Run the Android app

1. Open the repository root in Android Studio and sync Gradle.
2. Install Android SDK Platform 37 if prompted. The [app configuration](app/build.gradle.kts) supports devices running API 23 or later.
3. Run the `app` configuration on an emulator or device. Try the balance visibility and rotation checks above.

## Verify the privacy control

The [three ViewModel tests](app/src/test/java/com/example/clearspend/DashboardViewModelTest.kt) check that one tap hides the balance, a second tap restores it, and changing visibility preserves the name, balance value and transactions.

Run the debug unit tests from the repository root.

```sh
sh gradlew :app:testDebugUnitTest
```

On Windows, run `gradlew.bat :app:testDebugUnitTest`.

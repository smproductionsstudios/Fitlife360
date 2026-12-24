# FITLIFE 360

**Owned & Powered by SM PRODUCTIONS STUDIOS**

FITLIFE 360 is a production-minded native Android fitness, South African nutrition, goal-setting, and health tracking application built with **Kotlin, Jetpack Compose, Material Design 3, Firebase Authentication, and Cloud Firestore**.

## Brand Identity
- **Palette:** Obsidian Black (`#070A08`), Pure White (`#F6FAF7`), and Electric Green (`#00E676`)
- **Typography:** Space Grotesk, Plus Jakarta Sans, and JetBrains Mono (bundled locally in `app/src/main/res/font/`)
- **Currency:** South African Rand (`ZAR`)

## Key Modules
1. **Authentication & Registration Wizard:** Real Firebase Authentication using Google Sign-In via Jetpack Credential Manager, followed by a 3-step onboarding profile (full name, age, optional gender, height, weight, experience, primary goal, Home/Gym preference, dietary preferences, allergies, and safe targets with a 1,200 kcal minimum floor).
2. **Dashboard:** Personalized welcome, daily workout pick, hydration ring with `+250 mL` / `+500 mL` quick logs, steps & sleep cards, nutrition summary, active goals, motivational tips, and wellness disclaimers.
3. **Workout Centre:** Home, Gym, Beginner, Strength, Weight Loss, Muscle Building, Cardio, and Flexibility sessions with instructions, duration, difficulty, estimated calories, completion tracking, and workout history.
4. **Nutrition Centre:** South African affordable meals (Breakfast, Lunch, Dinner, Snacks) with ingredients, portion sizes, prep instructions, estimated macros, ZAR pricing, allergen warnings tailored to the user's profile, saved meals, and grocery shopping list builder.
5. **Personal Goals & Weekly Report:** Create/update/complete/delete realistic fitness and measurement goals with live activity summaries.
6. **Health Tracker:** Manual entry for water, steps, sleep, weight, waist, and chest measurements explicitly labeled **`ESTIMATE`** vs **`VERIFIED`**.
7. **Personal Profile:** Edit personal details, goals, dietary preferences, allergies, targets, and sign out safely.
8. **Membership (ZAR):** Honest Free (`R0`) and Pro (`R149/mo` or `R1,490/yr`) tier structure prepared for payment integration without simulating live billing.
9. **Notifications & Reminders:** Firestore-backed toggles for workout, hydration, and motivational reminders, preferred training time, Android 13+ runtime permission handling, and local test notifications.
10. **Admin Studio Dashboard:** Securely gated behind Firestore rules (`isAdmin()`) for managing members, workouts, South African meals, ZAR plans, announcements, and 1-tap catalog seeding.

## Firebase Setup
- **Database:** Named Enterprise Firestore database configured in `app/src/main/res/values/firebase_applet_config.xml` (`R.string.firestore_database_id`).
- **Config:** Place your project's `google-services.json` in `app/google-services.json` (never commit private server credentials or service account keys).
- **Security Rules:** Deploy `firestore.rules` matching `firebase-blueprint.json` so users can only access their own private records and only verified admins can mutate shared catalogs or membership tiers.
- **Optional Console Extensions:**
  - To add **Email/Password Auth** with password recovery alongside Google Sign-In, enable it in Firebase Console -> Authentication -> Sign-in method.
  - To add remote **Push Notifications**, enable Firebase Cloud Messaging (FCM).
  - To activate live **ZAR Subscription Billing**, connect PayFast, Peach Payments, or Google Play Billing and update `billingActive` in `/membershipPlans`.

## Testing Rules Locally
```bash
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

## Build APK / GitHub Deployment
1. Push this repository to GitHub (`.env`, `debug.keystore`, and `*-debug.log` are ignored via `.gitignore`).
2. Configure signing secrets in CI/CD or Android Studio.
3. Build debug/release with Gradle:
   ```bash
   ./gradlew :app:assembleDebug
   ```

## Safety & Health Disclaimer
FITLIFE 360 provides general wellness guidance and does not offer medical diagnoses, crash-diet protocols, or guaranteed weight-loss claims. Calorie and expenditure figures are estimates. Users should verify ingredient labels for allergies and consult qualified health professionals for medical guidance.

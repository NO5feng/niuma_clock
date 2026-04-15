# Home And Settings UX Implementation Plan

> **For agentic workers:** REQUIRED: Use superpowers:subagent-driven-development (if subagents available) or superpowers:executing-plans to implement this plan. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make the home screen react to settings changes through stable state flows and add a live preview summary card to the settings screen.

**Architecture:** Introduce small `ViewModel`-backed UI states for home and settings while reusing the existing storage and rule helpers. Keep current screens and dialogs, but move calculation timing and preview aggregation out of raw composables so updates become consistent and easier to test.

**Tech Stack:** Kotlin, Jetpack Compose, AndroidX Lifecycle ViewModel, StateFlow, existing MMKV-backed storage and rule helpers

---

## Chunk 1: Home Screen State Flow

### Task 1: Add the minimum lifecycle dependencies

**Files:**
- Modify: `gradle/libs.versions.toml`
- Modify: `app/build.gradle.kts`

- [ ] **Step 1: Add a failing compile target for ViewModel APIs**

Need `androidx.lifecycle:lifecycle-viewmodel-compose` and `androidx.lifecycle:lifecycle-runtime-compose` so home/settings screens can collect lifecycle-aware state.

- [ ] **Step 2: Add the minimal dependency entries**

Add version-catalog entries and wire them into the app module.

- [ ] **Step 3: Run a Gradle compile/test command**

Run: `JAVA_HOME='/Users/feng/Applications/Android Studio.app/Contents/jbr/Contents/Home' PATH="$JAVA_HOME/bin:$PATH" bash gradlew testDebugUnitTest`
Expected: build continues past dependency resolution

### Task 2: Introduce a focused home state model and failing tests

**Files:**
- Create: `app/src/main/java/com/example/niuma_clock/ui/home/HomeUiState.kt`
- Create: `app/src/main/java/com/example/niuma_clock/ui/home/HomeViewModel.kt`
- Create: `app/src/test/java/com/example/niuma_clock/HomeViewModelTest.kt`

- [ ] **Step 1: Write failing tests for state updates**

Cover:
- loading cached holiday state into display strings
- recalculating ticker values when config changes
- exposing zeroed countdown/income on rest days

- [ ] **Step 2: Run the new test to verify RED**

Run: `JAVA_HOME='/Users/feng/Applications/Android Studio.app/Contents/jbr/Contents/Home' PATH="$JAVA_HOME/bin:$PATH" bash gradlew testDebugUnitTest --tests com.example.niuma_clock.HomeViewModelTest`
Expected: FAIL because `HomeViewModel` state logic does not exist yet

- [ ] **Step 3: Implement the minimal ViewModel and state model**

Move ticker logic and config reads into the ViewModel. Keep storage access via existing helpers for now.

- [ ] **Step 4: Run the focused test again**

Expected: PASS

### Task 3: Wire the home screen to the ViewModel

**Files:**
- Modify: `app/src/main/java/com/example/niuma_clock/activity/MainActivity.kt`
- Modify: `app/src/main/java/com/example/niuma_clock/ui/HomeScreen.kt`

- [ ] **Step 1: Replace local home screen mutable state with collected ViewModel state**
- [ ] **Step 2: Remove direct preference reads from the composable**
- [ ] **Step 3: Keep existing UI visuals intact while binding them to the new state**
- [ ] **Step 4: Run focused home tests and `testDebugUnitTest`**

## Chunk 2: Settings Live Preview

### Task 4: Add a settings state model and failing preview tests

**Files:**
- Create: `app/src/main/java/com/example/niuma_clock/ui/settings/SettingsUiState.kt`
- Create: `app/src/main/java/com/example/niuma_clock/ui/settings/SettingsViewModel.kt`
- Create: `app/src/test/java/com/example/niuma_clock/SettingsViewModelTest.kt`

- [ ] **Step 1: Write failing tests for preview aggregation**

Cover:
- preview hourly wage from edited salary/time/rest values
- preview daily work hours
- preview selected work system/payday text

- [ ] **Step 2: Run the focused settings test to verify RED**

Run: `JAVA_HOME='/Users/feng/Applications/Android Studio.app/Contents/jbr/Contents/Home' PATH="$JAVA_HOME/bin:$PATH" bash gradlew testDebugUnitTest --tests com.example.niuma_clock.SettingsViewModelTest`
Expected: FAIL because preview state logic does not exist yet

- [ ] **Step 3: Implement the minimal settings ViewModel**

Track persisted values plus in-memory edits so dialog confirmations update preview immediately before screen exit.

- [ ] **Step 4: Run the focused settings test again**

Expected: PASS

### Task 5: Add the preview summary card to the settings UI

**Files:**
- Modify: `app/src/main/java/com/example/niuma_clock/activity/SettingsActivity.kt`
- Modify: `app/src/main/java/com/example/niuma_clock/ui/SettingsScreen.kt`

- [ ] **Step 1: Collect settings state from the ViewModel**
- [ ] **Step 2: Keep existing setting rows and dialogs, but route writes through the ViewModel**
- [ ] **Step 3: Add a bottom summary card showing live preview metrics**
- [ ] **Step 4: Ensure the card layout works with current visual style**

## Chunk 3: Regression And Cleanup

### Task 6: Verify the full flow

**Files:**
- Verify only

- [ ] **Step 1: Run focused home/settings tests**
- [ ] **Step 2: Run full unit tests and debug build**

Run: `JAVA_HOME='/Users/feng/Applications/Android Studio.app/Contents/jbr/Contents/Home' PATH="$JAVA_HOME/bin:$PATH" bash gradlew testDebugUnitTest assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Manually sanity-check changed files for dead state or duplicate calculations**

Plan complete and saved to `docs/superpowers/plans/2026-04-10-home-settings-ux.md`. Ready to execute.

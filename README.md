# DevFeedbackHub Analytics SDK for Android

Lightweight analytics SDK for [DevFeedbackHub](https://mkideabox.com/app/devfeedbackhub) - track tester behavior and goal completion in your Android app.

## Installation

### Gradle (Maven Central)

```kotlin
// build.gradle.kts
dependencies {
    implementation("io.github.rumururu:devfeedbackhub-analytics:1.0.0")
}
```

```groovy
// build.gradle
implementation 'io.github.rumururu:devfeedbackhub-analytics:1.0.0'
```

## Usage

### Initialize

```kotlin
// In Application.onCreate() or Activity
DFHAnalytics.init(
    context = this,
    requestId = "YOUR_REQUEST_ID",  // From DevFeedbackHub dashboard
    onGoalCompleted = { goalName, credits ->
        Log.d("App", "$goalName completed! +$credits credits")
    },
    onRecurringProgress = { goalName, completed, target ->
        Log.d("App", "$goalName: $completed/$target days")
    }
)
```

### Java

```java
DFHAnalytics.init(
    context,
    "YOUR_REQUEST_ID",
    null,  // deviceId (auto)
    (goalName, credits) -> {
        Log.d("App", goalName + " completed! +" + credits + " credits");
        return Unit.INSTANCE;
    },
    null,  // onRecurringProgress
    true   // debug
);
```

### Track Events

```kotlin
DFHAnalytics.track("app_open")
DFHAnalytics.track("login", mapOf("method" to "google"))
DFHAnalytics.track("purchase", mapOf("item" to "premium"), "shop_screen")
```

### Cleanup

```kotlin
// In onDestroy or when done
DFHAnalytics.dispose()
```

## Requirements

- Android API 21+
- INTERNET permission (added automatically by the SDK)

## License

MIT

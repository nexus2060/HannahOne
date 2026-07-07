# HannahOne Project Rules

## Environment Paths
- Always set `$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"` when running Gradle commands.
- Use the Android CLI path: `C:\Users\kuazm\AppData\AndroidCLI\android.exe` instead of `android` directly.
- The project root package is `com.example.hannahone`.

## Architecture & Frameworks
- **Navigation**: Use Navigation3 (`androidx.navigation3.runtime.NavKey`) for routing and `rememberNavBackStack`. Do not implement legacy String-based routing.
- **State Management**: Every screen state should be managed in a `ViewModel` utilizing Kotlin `StateFlow` and Compose `collectAsState()` or `collectAsStateWithLifecycle()`.
- **Theme**: Stick to custom vibrant neon dark-theme aesthetics (deep navy backgrounds `#0F0C20` and gradient overlays) for visual consistency.
- **Testing**: Use JUnit 4 for unit tests. Write ViewModel tests synchronously by reading `.value` or `.first()` from the StateFlow.

## Workflow Optimization
- Batch edits inside a single file using `multi_replace_file_content` instead of separate sequential edits to save prompt turns and context window size.

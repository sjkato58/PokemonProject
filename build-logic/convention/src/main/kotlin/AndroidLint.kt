import com.android.build.api.dsl.Lint

/** Lint rules shared by every Android module. */
internal fun Lint.configureProjectLint() {
    warningsAsErrors = true
    // New library releases must not break the build, and some versions are held back on purpose.
    disable += setOf("AndroidGradlePluginVersion", "GradleDependency", "NewerVersionAvailable")
}

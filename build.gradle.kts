plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    // For google services, keep as is or update if needed
    id("com.google.gms.google-services") version "4.4.3" apply false
}

plugins {
    id("multiplatform-convention")
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.sqldelight)
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                implementation(project(":core:architecture"))
                implementation(project(":core:config"))
                implementation(project(":core:datetime"))
                implementation(project(":core:injection"))
                implementation(project(":core:localization"))
                implementation(project(":core:logging"))
                implementation(project(":core:network"))
                implementation(project(":core:persistence"))
                implementation(project(":core:serialization"))
                implementation(project(":core:system"))
                implementation(project(":core:view"))
                implementation(libs.compose.resources)
                implementation(libs.compose.preview)
                implementation(libs.compose.foundation)
                implementation(libs.compose.material3)
                implementation(libs.compose.navigation3.runtime)
                implementation(libs.kotlinx.serialization.json)
                implementation(libs.sqldelight.coroutines)
            }
        }
        commonTest {
            dependencies {
                implementation(project(":core:test"))
            }
        }
        all {
            languageSettings {
                optIn("kotlin.time.ExperimentalTime")
            }
        }
    }
}

sqldelight {
    databases {
        create("SqlDelightApi") {
            val appNamespace = rootProject.extra["appNamespace"] as String
            packageName.set("$appNamespace.data")
        }
    }
}
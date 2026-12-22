plugins {
    id("feature-convention")
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                // TODO: Pull via feature-convention
                implementation(project(":feature:navigation"))
            }
        }
    }
}
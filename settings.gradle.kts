pluginManagement {
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id == "org.jetbrains.kotlin.plugin.compose") {
                // Official implementation module named by the pinned plugin marker.
                useModule("org.jetbrains.kotlin:compose-compiler-gradle-plugin:${requested.version}")
            }
        }
    }
    repositories {
        // Resolve Kotlin plugin markers and implementation through Maven Central,
        // without depending on Google Maven or Plugin Portal for those groups.
        exclusiveContent {
            forRepository { mavenCentral() }
            filter { includeGroupByRegex("org[.]jetbrains[.]kotlin([.].*)?") }
        }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "NYX"
include(":app")

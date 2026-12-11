pluginManagement {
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

pluginManagement {
    repositories {
        // Everything the build needs is committed under libs/m2, in standard Maven
        // layout, so resolution works with no network at all. The remote repositories
        // stay as a fallback for anything added later.
        maven { url = uri("libs/m2") }
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven { url = uri("libs/m2") }
        google()
        mavenCentral()
    }
}

rootProject.name = "HanumanChalisaOdia"
include(":app")

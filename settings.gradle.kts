pluginManagement {
    repositories {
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
        if (providers.environmentVariable("MAPBOX_PUBLIC_TOKEN").isPresent) {
            maven("https://api.mapbox.com/downloads/v2/releases/maven") {
                content { includeGroupByRegex("com\\.mapbox(\\..*)?") }
            }
        }
    }
}

rootProject.name = "RentNear"
include(":app")

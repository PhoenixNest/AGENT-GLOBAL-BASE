pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupByRegex(".*google.*")
                includeGroupByRegex(".*android.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            mavenContent {
                includeGroupByRegex(".*google.*")
                includeGroupByRegex(".*android.*")
            }
        }
        mavenCentral()
        // Mapbox Maven repository — credentials from local.properties or CI secret (ADR-008)
        maven {
            url = uri("https://api.mapbox.com/downloads/v2/releases/maven")
            credentials {
                username = "mapbox"
                // MAPBOX_SECRET_TOKEN read from local.properties (gradleProperty) or CI env.
                // Never hardcoded — see key-index.csv and ADR-008.
                password =
                    providers
                        .gradleProperty("MAPBOX_SECRET_TOKEN")
                        .orElse(providers.environmentVariable("MAPBOX_SECRET_TOKEN"))
                        .orElse("")
                        .get()
            }
            authentication {
                create<BasicAuthentication>("basic")
            }
        }
    }
}

rootProject.name = "mapaper"
include(":app", ":domain", ":data", ":presentation")

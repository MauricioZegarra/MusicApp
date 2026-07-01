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
    }
}
rootProject.name = "MusicApp"
include(":app")
include(":core:domain")
include(":core:data")
include(":core:common")
include(":feature:player")
include(":feature:library")
include(":feature:playlist")
include(":feature:metadata")
include(":feature:sync")
include(":desktop")

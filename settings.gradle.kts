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

rootProject.name = "cnc-toolbox"

include(":app")
include(":core:model")
include(":core:ui")
include(":feature:tolerances")
include(":feature:cutting-speeds")
include(":feature:threads")
include(":feature:geometry")
include(":feature:gcode")

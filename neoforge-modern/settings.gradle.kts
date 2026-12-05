pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.neoforged.net/releases/")
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven("https://maven.neoforged.net/releases/")
    }
}

rootProject.name = "notkillable-neoforge"
include(":1.21.1")
include(":26.3")

include(":1.21.11")

pluginManagement {
    repositories {
        maven("https://maven.wagyourtail.xyz/releases/")
        maven("https://maven.wagyourtail.xyz/snapshots/")
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven("https://maven.fabricmc.net/")
    }
}

rootProject.name = "notkillable"
include(":fabric:1.14.4")
include(":fabric:1.15.2")
include(":fabric:1.16.5")
include(":fabric:1.17.1")
include(":fabric:1.18.2")
include(":fabric:1.19.4")
include(":fabric:1.20.1")

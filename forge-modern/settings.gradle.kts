pluginManagement {
    repositories {
        maven("https://maven.minecraftforge.net/")
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

listOf("1.17.1", "1.18.2", "1.19.4", "1.20.1", "1.21.1").forEach {
    rootDir.resolve(it).mkdirs()
}

rootProject.name = "notkillable-forge-modern"
include(":1.17.1")
include(":1.18.2")
include(":1.19.4")
include(":1.20.1")
include(":1.21.1")

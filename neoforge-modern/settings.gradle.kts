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

listOf("1.21.1", "1.21.11", "26.3").forEach {
    rootDir.resolve(it).mkdirs()
}

rootProject.name = "notkillable-neoforge"
include(":1.21.1")
include(":1.21.11")
include(":26.3")

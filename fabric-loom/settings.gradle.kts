pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven("https://maven.fabricmc.net/")
    }
}

rootDir.resolve("26.3").mkdirs()

rootProject.name = "notkillable-fabric-modern"
include(":26.3")

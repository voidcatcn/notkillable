pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        gradlePluginPortal()
        mavenCentral()
    }
}

rootDir.resolve("1.21.11").mkdirs()

rootProject.name = "notkillable-fabric-1.21.11"
include(":1.21.11")

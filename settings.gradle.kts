rootProject.name = "jabrefnativelab"

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }

    versionCatalogs {
        create("libs") {
            version("java.string.similarity", "2.0.0")
        }
    }
}
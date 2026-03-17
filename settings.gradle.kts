rootProject.name = "jabrefnativelab"

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }

    versionCatalogs {
        create("libs") {
            version("org.eclipse.jgit", "7.5.0.202512021534-r")
        }
    }
}
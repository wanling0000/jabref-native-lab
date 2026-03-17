rootProject.name = "jabrefnativelab"

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }

    versionCatalogs {
        create("libs") {
            version("org.apache.pdfbox", "3.0.6")
            version("org.apache.xmpbox", "3.0.6")
        }
    }
}
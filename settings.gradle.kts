rootProject.name = "jabrefnativelab"

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }

    versionCatalogs {
        create("libs") {
            version("org.apache.lucene.core", "10.4.0")
            version("org.apache.lucene.analysis.common", "10.4.0")
            version("org.apache.lucene.queryparser", "10.4.0")
            version("org.apache.lucene.highlighter", "10.4.0")
        }
    }
}
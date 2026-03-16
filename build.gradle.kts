plugins {
    id("java")
    id("application")
    id("org.graalvm.buildtools.native") version "0.11.1"

    id("org.gradlex.java-module-dependencies") version "1.12.1"
    id("org.gradlex.extra-java-module-info") version "1.14"
}

group =
    "org.example"
version =
    "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

application {
    mainClass.set("org.example.HelloWorld")
}

tasks.test {
    useJUnitPlatform()
}

graalvmNative {
    binaries {
        named("main") {
            imageName.set("hello")
        }
    }
}

extraJavaModuleInfo {
    automaticModule("info.debatty:java-string-similarity", "java.string.similarity")
    automaticModule("net.jcip:jcip-annotations", "net.jcip.annotations")
}
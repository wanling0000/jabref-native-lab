plugins {
    id("java")
    id("application")
    id("org.graalvm.buildtools.native") version "0.11.1"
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

dependencies {
    implementation("com.google.guava:guava:33.5.0-jre")

    implementation("commons-io:commons-io:2.21.0")

    implementation("org.apache.commons:commons-lang3:3.20.0")

    implementation("org.apache.commons:commons-text:1.15.0")

    implementation("org.apache.commons:commons-csv:1.14.1")


    testImplementation(
        platform(
            "org.junit:junit-bom:5.10.0"
        )
    )
    testImplementation(
        "org.junit.jupiter:junit-jupiter"
    )
    testRuntimeOnly(
        "org.junit.platform:junit-platform-launcher"
    )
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
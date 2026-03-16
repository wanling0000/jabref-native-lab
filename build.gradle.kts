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
    implementation("org.apache.httpcomponents.core5:httpcore5:5.4.1")
    implementation("org.jsoup:jsoup:1.22.1")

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
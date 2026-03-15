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
    implementation("org.slf4j:slf4j-api:2.0.17")

    runtimeOnly("org.slf4j:jul-to-slf4j:2.0.17")
    runtimeOnly("org.apache.logging.log4j:log4j-to-slf4j:2.25.3")
    runtimeOnly("org.tinylog:slf4j-tinylog:2.7.0")
    runtimeOnly("org.tinylog:tinylog-api:2.7.0")
    runtimeOnly("org.tinylog:tinylog-impl:2.7.0")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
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
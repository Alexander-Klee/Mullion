plugins {
    kotlin("jvm") version "2.4.10"
    kotlin("plugin.serialization") version "2.0.20"
    id("io.ktor.plugin") version "3.4.2"

    id("com.gradleup.shadow") version "9.4.1"
}

group = "de.amklee"
version = "1.0-SNAPSHOT"

application {
    mainClass.set("de.amklee.MainKt")
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.slf4j:slf4j-jdk14:2.0.17")

    implementation("io.ktor:ktor-server-core")
    implementation("io.ktor:ktor-server-cio")
    implementation("io.ktor:ktor-server-websockets")
    implementation("io.ktor:ktor-serialization-kotlinx-json")

    implementation("org.jetbrains.kotlinx:kotlinx-html-jvm:0.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
}

kotlin {
    jvmToolchain(25)
}

tasks.test {
    useJUnitPlatform()
}
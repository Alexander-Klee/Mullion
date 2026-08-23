plugins {
    kotlin("jvm") version "2.4.10"
    id("io.ktor.plugin") version "3.4.2"
}

group = "de.amklee"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.slf4j:slf4j-jdk14:2.0.17")

    implementation("io.ktor:ktor-server-core")
    implementation("io.ktor:ktor-server-cio")

    implementation("org.jetbrains.kotlinx:kotlinx-html-jvm:0.12.0")
}

kotlin {
    jvmToolchain(25)
}

tasks.test {
    useJUnitPlatform()
}
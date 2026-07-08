plugins {
    kotlin("jvm") version "1.9.23"
    application
    id("io.github.goooler.shadow") version "8.1.8"
}

group = "ru.mvideo.stock"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("ch.qos.logback:logback-classic:1.5.3")
    implementation("io.github.microutils:kotlin-logging-jvm:3.0.5")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0")
    implementation("com.github.doyaaaaaken:kotlin-csv-jvm:1.9.3")
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(17)
}

application {
    mainClass.set("ru.mvideo.stock.MainKt")
    applicationDefaultJvmArgs = listOf()
}

tasks.withType<JavaExec> {
    args = listOf("data/input.csv", "data/output.csv")
}
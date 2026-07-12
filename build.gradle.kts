plugins {
    kotlin("jvm") version "2.3.20"
    id("io.kotest").version("6.2.2")
    application
}

group = "net.marcusw"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

application {
    mainClass = "MainKt"
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation("io.kotest:kotest-runner-junit5:6.2.2")
    testImplementation("io.kotest:kotest-property:6.2.2")
}

kotlin {
    jvmToolchain(25)
}

kotest {
    enablePowerAssert = true
}

tasks.run {
    args("balances.csv", "transactions.csv")
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showStandardStreams = true
        showCauses = true
        showStackTraces = true
    }
}
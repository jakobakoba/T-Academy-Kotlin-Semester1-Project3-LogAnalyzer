plugins {
    kotlin("jvm") version "2.2.0"
    application
    id("com.diffplug.spotless") version "6.25.0"
}

group = "academy"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation(kotlin("stdlib"))

    // Тестирование (по желанию)
    testImplementation("org.junit.jupiter:junit-jupiter:5.9.3")
    testImplementation("org.assertj:assertj-core:3.24.2")
    testImplementation(kotlin("test"))
}

application {
    mainClass.set("ApplicationKt")
}
tasks.test {
    useJUnitPlatform()
}
tasks.jar {
    archiveBaseName.set("hw-3-log-analyzer-1.0")
    archiveVersion.set("1.0")
    manifest {
        attributes["Main-Class"] = "ApplicationKt"
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from({
        configurations.runtimeClasspath.get()
            .filter { it.name.endsWith(".jar") }
            .map { zipTree(it) }
    })
}
tasks.build {
    dependsOn(tasks.jar)
}
kotlin {
    jvmToolchain(24)
}
spotless {
    kotlin {
        ktlint("0.50.0")
    }
    kotlinGradle {
        target("*gradle.kts", "buildSrc/**/*.kt")
        ktlint("0.50.0")
    }
}

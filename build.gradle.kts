plugins {
    kotlin("jvm") version "2.2.0"
    application
    id("com.diffplug.spotless") version "6.25.0"
    id("jacoco")
}

group = "academy"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation(kotlin("stdlib"))

    // picocli — CLI библиотека
    implementation("info.picocli:picocli:4.7.0")

    // log4k2
    implementation("org.apache.logging.log4j:log4j-core:2.25.1")
    implementation("org.apache.logging.log4j:log4j-api:2.25.1")
    implementation("org.apache.logging.log4j:log4j-slf4j2-impl:2.25.1")
    implementation("org.apache.logging.log4j:log4j-jul:2.25.1")
    implementation("org.apache.logging.log4j:log4j-layout-template-json:2.25.1")

    // Тестирование (по желанию)
    testImplementation("org.junit.jupiter:junit-jupiter:5.9.3")
    testImplementation("org.assertj:assertj-core:3.24.2")
    testImplementation(kotlin("test"))
}

application {
    mainClass.set("academy.ApplicationKt")
}
tasks.test {
    useJUnitPlatform()
}
tasks.jar {
    archiveBaseName.set("hw-3-log-analyzer")
    archiveVersion.set("1.0")
    manifest {
        attributes["Main-Class"] = "academy.ApplicationKt"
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
tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}
tasks.jacocoTestReport {
    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(false)
    }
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

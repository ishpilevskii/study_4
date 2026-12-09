plugins {
    id("io.qameta.allure") version "2.12.0" apply false
}

allprojects {
    group = "inno.tech.study"
    version = "1.0-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "java")

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        testLogging {
            events("passed", "skipped", "failed")
            showStandardStreams = true
        }
    }
}

tasks.register("smokeApi") {
    group = "verification"
    description = "Smoke-прогон API-автотестов"
    dependsOn(":api-tests:smokeApi")
}

tasks.register("smokeUi") {
    group = "verification"
    description = "Smoke-прогон UI-автотестов"
    dependsOn(":ui-tests:smokeUi")
}

tasks.register("smoke") {
    group = "verification"
    description = "Smoke API + UI"
    dependsOn("smokeApi", "smokeUi")
}

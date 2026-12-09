plugins {
    id("java")
    id("io.qameta.allure") version "2.12.0"
}

group = "inno.tech.study"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

val allureVersion = "2.29.0"

allure {
    adapter {
        autoconfigure.set(true)
        aspectjWeaver.set(true)
        frameworks {
            junit5 {
                adapterVersion.set(allureVersion)
            }
        }
    }
    report {
        version.set(allureVersion)
    }
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.assertj:assertj-core:3.27.7")
    implementation("io.rest-assured:rest-assured:6.2.0")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.19.2")
    implementation("org.seleniumhq.selenium:selenium-java:4.54.0")
    implementation("com.codeborne:selenide:7.19.3")
    testImplementation("org.aeonbits.owner:owner:1.0.12")
    testImplementation("io.qameta.allure:allure-selenide:$allureVersion") {
        exclude(group = "com.codeborne", module = "selenide")
    }
    testImplementation("io.qameta.allure:allure-rest-assured:$allureVersion")
}

tasks.test {
    useJUnitPlatform()
    systemProperty("allure.results.directory", layout.buildDirectory.dir("allure-results").get().asFile.absolutePath)
}

tasks.register<Test>("runAllTests") {
    group = "verification"
    description = "Запускает автотесты с фильтрацией по тегу base-java и пакету inno.tech.study."
    useJUnitPlatform {
        includeTags("base-java")
    }
    filter {
        includeTestsMatching("inno.tech.study.*")
    }
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
}

tasks.register("testRunIsOver") {
    group = "verification"
    description = "Пишет в консоль сообщение после прогона тестов."
    dependsOn("runAllTests")
    doLast {
        println("Test run is over")
    }
}

tasks.register<Test>("runApiTests") {
    group = "verification"
    description = "Запускает все API-тесты (тег api)."
    useJUnitPlatform {
        includeTags("api")
    }
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
    systemProperty("allure.results.directory", layout.buildDirectory.dir("allure-results").get().asFile.absolutePath)
    testLogging {
        events("passed", "skipped", "failed")
        showStandardStreams = true
    }
}

tasks.register<Test>("runAllureHomeworkTests") {
    group = "verification"
    description = "UI Lesson9 + API Theme4 для Allure-отчёта."
    useJUnitPlatform()
    filter {
        includeTestsMatching("inno.tech.study.TestTheme4Task2")
        includeTestsMatching("inno.tech.study.TestLesson9PageObject")
    }
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
    systemProperty("allure.results.directory", layout.buildDirectory.dir("allure-results").get().asFile.absolutePath)
    testLogging {
        events("passed", "skipped", "failed")
        showStandardStreams = true
    }
}

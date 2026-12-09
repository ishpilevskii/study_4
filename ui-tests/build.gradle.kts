plugins {
    id("io.qameta.allure")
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
    implementation(project(":common"))
    implementation(project(":api-tests"))
    implementation("org.seleniumhq.selenium:selenium-java:4.54.0")
    implementation("com.codeborne:selenide:7.19.3")
    implementation("io.qameta.allure:allure-java-commons:$allureVersion")

    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.assertj:assertj-core:3.27.7")
    testImplementation("io.qameta.allure:allure-selenide:$allureVersion") {
        exclude(group = "com.codeborne", module = "selenide")
    }
}

tasks.test {
    systemProperty(
        "allure.results.directory",
        layout.buildDirectory.dir("allure-results").get().asFile.absolutePath
    )
}

tasks.register<Test>("smokeUi") {
    group = "verification"
    description = "Smoke-прогон UI (тег smoke)"
    useJUnitPlatform {
        includeTags("smoke")
    }
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
    systemProperty(
        "allure.results.directory",
        layout.buildDirectory.dir("allure-results").get().asFile.absolutePath
    )
}

plugins {
    `java-library`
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
    api("io.rest-assured:rest-assured:6.2.0")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.19.2")
    implementation("io.qameta.allure:allure-rest-assured:$allureVersion")
    api("io.qameta.allure:allure-java-commons:$allureVersion")
    api("org.assertj:assertj-core:3.27.7")

    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    systemProperty(
        "allure.results.directory",
        layout.buildDirectory.dir("allure-results").get().asFile.absolutePath
    )
}

tasks.register<Test>("smokeApi") {
    group = "verification"
    description = "Smoke-прогон API (тег smoke)"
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

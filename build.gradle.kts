import org.gradle.api.tasks.javadoc.Javadoc

plugins {
    java
}

group = "io.github.hebei77"
version = "0.1.2"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.264-stable")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

tasks.processResources {
    filesMatching("paper-plugin.yml") {
        expand("version" to project.version.toString())
    }
}

tasks.jar {
    archiveBaseName = "SequenceGuard"
    // The license travels with the binary (GPL-3.0).
    from(project.rootDir.resolve("LICENSE"))
}

tasks.withType<Javadoc> {
    options.encoding = "UTF-8"
}

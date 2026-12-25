plugins {
    java
    id("com.gradleup.shadow") version "9.4.1"
}

group = "me.davidml16"
version = "2.7.4"
description = "ACubelets"

repositories {
    maven("https://jitpack.io")
    maven("https://repo.codemc.io/repository/maven-public/")
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
    maven("https://repo.fancyinnovations.com/releases")
    maven("https://repo.codemc.io/repository/creatorfromhell/")
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    maven("https://libraries.minecraft.net/")
    maven("https://repo.papermc.io/repository/maven-public/")
    mavenCentral()
    mavenLocal()
}

dependencies {
    compileOnly("dev.folia:folia-api:1.21.11-R0.1-SNAPSHOT")
    compileOnly("com.mojang:authlib:7.0.61")
    implementation("org.apache.commons:commons-lang3:3.20.0")
    implementation("com.googlecode.json-simple:json-simple:1.1")
    compileOnly("me.filoghost.holographicdisplays:holographicdisplays-api:3.0.0")
    compileOnly("com.github.decentsoftware-eu:decentholograms:2.9.9")
    implementation("com.zaxxer:HikariCP:7.0.2")
    compileOnly("org.slf4j:slf4j-api:2.0.17")
    compileOnly("me.clip:placeholderapi:2.12.2")
    compileOnly("com.github.retrooper:packetevents-spigot:2.11.2")
    compileOnly("io.github.miniplaceholders:miniplaceholders-api:3.0.1")
    compileOnly("de.oliver:FancyHolograms:2.9.1")
    compileOnly("net.milkbowl.vault:VaultUnlockedAPI:2.20")
    implementation("io.github.bananapuncher714:nbteditor:8.0.0")
    implementation("com.github.cryptomorin:XSeries:13.7.1")
    implementation("org.jetbrains:annotations:26.1.0")
    implementation("org.jsoup:jsoup:1.22.1")
    compileOnly("org.projectlombok:lombok:1.18.44")
    annotationProcessor("org.projectlombok:lombok:1.18.44")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

tasks.compileJava {
    options.encoding = "UTF-8"
    options.release.set(21)
}


tasks {
    processResources {
        filteringCharset = "UTF-8"
        filesMatching("paper-plugin.yml") {
            expand("version" to project.version)

        }
    }

    jar { enabled = false }

    shadowJar {
        mergeServiceFiles()
        archiveBaseName.set("ACubelets")
        archiveClassifier.set("")
        // Keep reflective dependencies intact.
    }

    build {
        dependsOn(shadowJar)
    }
}

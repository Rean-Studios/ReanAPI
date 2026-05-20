plugins {
    `java-library`
    `maven-publish`
    alias(libs.plugins.shadow)
}

group = "net.reanstudios"
version = "1.0.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
    withSourcesJar()
    withJavadocJar()
}

repositories {
    mavenLocal()
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://maven.canvasmc.io/snapshots")
    maven("https://repo.feathermc.net/artifactory/maven-releases")
    maven("https://jitpack.io")
    maven("https://repo.tcoded.com/releases")
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
}

dependencies {
    compileOnly(libs.canvas)

    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)

    compileOnly(libs.annotations)
    compileOnly(libs.placeholderapi)

    compileOnly(libs.vault) {
        exclude(group = "org.bukkit", module = "bukkit")
    }

    api(libs.folialib)
    api(libs.hikari)
    api(libs.sqlite)
    api(libs.h2)

    compileOnly(libs.mysql)
    compileOnly(libs.postgres)
    compileOnly(libs.mariadb)
    compileOnly(libs.mongodb)
    compileOnly(libs.jedis)
}

tasks {
    jar {
        enabled = false
    }

    shadowJar {
        archiveFileName = "${rootProject.name}-${project.version}.jar"
        archiveClassifier = null

        relocate("com.tcoded.folialib", "net.reanstudios.lib.folialib")
        relocate("com.zaxxer.hikari", "net.reanstudios.lib.hikari")
        relocate("org.sqlite", "net.reanstudios.lib.sqlite")
        relocate("org.h2", "net.reanstudios.lib.h2")

        mergeServiceFiles()
        exclude("META-INF/maven/**")
        exclude("META-INF/proguard/**")
        exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
        exclude("module-info.class")

        manifest {
            attributes["Implementation-Version"] = rootProject.version
        }
    }

    assemble {
        dependsOn(shadowJar)
    }

    withType<JavaCompile> {
        options.encoding = Charsets.UTF_8.name()
        options.release = 21
    }

    withType<Javadoc> {
        options.encoding = Charsets.UTF_8.name()
        (options as StandardJavadocDocletOptions).addStringOption("Xdoclint:none", "-quiet")
    }

    defaultTasks("build")
}

publishing {
    publications {
        create<MavenPublication>("gpr") {
            artifactId = "reanapi"
            from(components["java"])
        }
    }
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/bytezlol/FlameAPI")
            credentials {
                username = project.findProperty("gpr.user") as String? ?: System.getenv("GITHUB_ACTOR")
                password = project.findProperty("gpr.key") as String? ?: System.getenv("GITHUB_TOKEN")
            }
        }
    }
}
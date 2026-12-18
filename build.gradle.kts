import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType

plugins {
    id("java")
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "com.local.gittoolbox"
version = "1.3.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        create("IU", "2026.3.1")
        bundledPlugin("Git4Idea")
        pluginVerifier()
        zipSigner()
    }
    testImplementation("junit:junit:4.13.2")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

intellijPlatform {
    pluginConfiguration {
        name = "GitToolBox Lite"
        version = project.version.toString()
        vendor {
            name = "Local"
        }
        description = """
            <p>A lightweight local Git assistant for IntelliJ IDEA, inspired by GitToolBox.</p>
            <ul>
              <li>Inline blame at the end of the current editor line</li>
              <li>Status bar widget with branch, ahead/behind, and current line blame</li>
              <li>Quick popup with Fetch / Pull / Push actions</li>
              <li>File blame and repository log dialogs</li>
              <li>Project view file status colors</li>
              <li>Optional background auto-fetch</li>
              <li>English, Simplified/Traditional Chinese, Japanese, Korean, Russian, Spanish and Portuguese UI</li>
            </ul>
        """.trimIndent()
        ideaVersion {
            sinceBuild = "262"
            untilBuild = provider { "263.*" }
        }
    }
    pluginVerification {
        ides {
            create(IntelliJPlatformType.IntellijIdeaUltimate, "2026.3.1")
            create(IntelliJPlatformType.IntellijIdeaUltimate, "2026.2.2")
        }
    }
}

tasks.test {
    useJUnit()
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

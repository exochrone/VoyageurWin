import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(projects.shared)

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
}

compose.desktop {
    application {
        mainClass = "com.jb.voyageur.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Deb, TargetFormat.Rpm)
            packageName = "Voyageur"
            packageVersion = "1.0.0"
            description = "Création de personnage pour Rêve de Dragon"
            vendor = "Julien"
            copyright = "© 2026 Julien"
            modules("java.instrument", "java.prefs", "java.desktop", "java.xml.crypto", "jdk.unsupported")

            linux {
                iconFile.set(project.file("src/main/resources/icon.png"))
                shortcut = true
                menuGroup = "Game;RolePlaying;"
                packageName = "voyageur"
                debMaintainer = "voyageur@3d6.fr"
                appCategory = "Game"
                rpmLicenseType = "Proprietary"
            }

            macOS {
                bundleID = "com.jb.voyageur"
                dockName = "Voyageur"
                iconFile.set(project.file("src/main/resources/icon.icns"))
            }

            windows {
                shortcut = true
                menu = true
                upgradeUuid = "68c17666-b333-4f9e-a89e-4c0429f5263a"
                iconFile.set(project.file("src/main/resources/icon.ico"))
            }
        }
    }
}

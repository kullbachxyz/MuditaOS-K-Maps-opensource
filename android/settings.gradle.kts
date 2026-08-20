// Muditas privates Nexus ist hier raus: es lieferte nur das Sentry-Plugin und
// drei Artefakte (kompakt-ui, sentry-sdk, about-libraries). Ohne Zugangsdaten
// wurde die URL zum String "null" und der Build brach schon beim Auflösen ab.
// Was davon wirklich gebraucht wird — das Designsystem — kommt jetzt über
// :kompakt-ui aus com.mudita:MMD von Maven Central.
pluginManagement {
    repositories {
        mavenCentral()
        google()
        gradlePluginPortal()
    }
}

include(":app")
include(":MapJava")
include(":MapApi")
include(":kompakt-ui")

include(":pagination")
project(":pagination").projectDir = File(rootProject.projectDir, "compose/pagination")

include(":data")
project(":data").projectDir = File(rootProject.projectDir, "compose/data")

include(":common")
project(":common").projectDir = File(rootProject.projectDir, "compose/common")

File(rootProject.projectDir, "compose/screens")
    .listFiles()
    ?.forEach { moduleFile ->
        val moduleName = ":${moduleFile.name}"
        include(moduleName)
        project(moduleName).projectDir = moduleFile
    }

include(":frontitude")

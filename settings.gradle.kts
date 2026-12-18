pluginManagement {
    repositories {
        maven { url = uri("http://127.0.0.1:8123/") }
        mavenCentral()
        google()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven { url = uri("http://127.0.0.1:8123/") }
        mavenCentral()
        google()
    }
}

rootProject.name = "Hesabdar"
include(":app")

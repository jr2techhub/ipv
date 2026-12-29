pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        google()
        // dl.google.com devuelve 404 en esta red; espejo Aliyun como respaldo
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/gradle-plugin")
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/central")
        google()
        mavenCentral()
    }
}
rootProject.name = "IPV-POS"
include(":app")

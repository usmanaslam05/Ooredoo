pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven { url = uri("https://csj-sdk.oss-cn-hangzhou.aliyuncs.com/maven/") }
        google()
        mavenCentral()
    }
}

rootProject.name = "Ooredoo_Robot_App"
include(":app", ":domain", ":data")

//":newSceneSDK"

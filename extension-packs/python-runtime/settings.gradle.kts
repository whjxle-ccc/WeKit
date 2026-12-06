pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven("https://chaquo.com/maven")
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google { content { excludeGroup("dev.kitty.app") } }
        mavenCentral { content { excludeGroup("dev.kitty.app") } }
        val apiRepository = providers.gradleProperty("kittyPythonApiRepo")
            .orElse(System.getenv("KITTY_PYTHON_API_REPO") ?: "")
        if (apiRepository.isPresent && apiRepository.get().isNotBlank()) {
            maven {
                name = "KittyPythonApi"
                url = uri(apiRepository.get())
                content { includeGroup("dev.kitty.app") }
            }
        }
    }
    versionCatalogs {
        create("libs") { from(files("../../gradle/libs.versions.toml")) }
    }
}

rootProject.name = "kitty-python-runtime"
include(":runtime")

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
        maven {
            url = uri("https://artifact.bytedance.com/repository/Volcengine")
            name = "Volcengine"
        }
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://artifact.bytedance.com/repository/Volcengine")
            name = "Volcengine"
        }
    }
}

rootProject.name = "PicoSpatialTutorial"

include(":00-plane-detection")
include(":01-spatial-containers")
include(":02-spatial-gestures")
include(":03-spatial-portal")
include(":04-3d-model-loading")
include(":05-spatial-physics")
include(":06-spatial-audio")
include(":07-spatial-attachments")
include(":08-spatial-ml-privacy")
include(":09-4d-tesseract")

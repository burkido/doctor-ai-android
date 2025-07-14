pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

gradle.startParameter.excludedTaskNames.addAll(listOf(":build-logic:convention:testClasses"))
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "MedicineAI"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
include(":app")
include(":auth:data")
include(":auth:domain")
include(":auth:presentation")
include(":core:presentation:designsystem")
include(":core:presentation:ui")
include(":core:domain")
include(":core:data")
include(":core:database")
include(":core:network")
include(":core:datastore")
include(":core:common")
include(":core:datastore-proto")
include(":core:model")
include(":inbox:presentation")
include(":inbox:data")
include(":inbox:domain")
include(":home:presentation")
include(":home:data")
include(":home:domain")
include(":onboarding:presentation")
include(":chat:presentation")
include(":chat:domain")
include(":chat:data")
include(":chat:remote")
include(":chat:local")
include(":legal:presentation")
include(":help:presentation")
include(":help:data")
include(":help:domain")
include(":core:analytics")
include(":ad:data")
include(":ad:domain")
include(":ad:local")
include(":ad:remote")
include(":paywall:presentation")
include(":paywall:data")
include(":paywall:domain")

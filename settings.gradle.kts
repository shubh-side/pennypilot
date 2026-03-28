pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

rootProject.name = "pennypilot"

include(
    "services:auth-service",
    "services:transaction-service",
    "services:budget-service",
    "services:analytics-service",
    "services:notification-service",
    "services:api-gateway"
)

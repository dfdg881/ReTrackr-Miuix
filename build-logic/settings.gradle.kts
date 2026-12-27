// 约定插件的独立构建（重构计划 §2.2、第 2 步）。根工程的 settings.gradle.kts 用 includeBuild 引入。
dependencyResolutionManagement {
    repositories {
        // 海外 CI（GitHub Actions）官方仓库优先，国内本地镜像优先
        val ciOfficialFirst = System.getenv("CI") == "true" || System.getenv("GITHUB_ACTIONS") == "true"
        if (ciOfficialFirst) {
            google()
            mavenCentral()
            gradlePluginPortal()
        }
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/public")
        maven("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/")
        if (!ciOfficialFirst) {
            google()
            mavenCentral()
            gradlePluginPortal()
        }
    }
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"
include(":convention")

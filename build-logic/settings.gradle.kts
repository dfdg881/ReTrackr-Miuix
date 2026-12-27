// 约定插件的独立构建（重构计划 §2.2、第 2 步）。根工程的 settings.gradle.kts 用 includeBuild 引入。
dependencyResolutionManagement {
    repositories {
        // 国内镜像优先，官方仓库兜底
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/public")
        maven("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/")
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"
include(":convention")

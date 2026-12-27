pluginManagement {
    // 约定插件：trackr.android.application / trackr.kmp.library / trackr.kmp.compose / trackr.kmp.feature
    includeBuild("build-logic")
    // GitHub Actions 等海外 CI 上国内镜像不可达或被拒，官方仓库优先；本地仍镜像优先加速
    val ciOfficialFirst = System.getenv("CI") == "true" || System.getenv("GITHUB_ACTIONS") == "true"
    repositories {
        if (ciOfficialFirst) {
            google()
            mavenCentral()
            gradlePluginPortal()
        }
        maven("https://maven.aliyun.com/repository/gradle-plugin")
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/public")
        if (!ciOfficialFirst) {
            google()
            mavenCentral()
            gradlePluginPortal()
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    val ciOfficialFirst = System.getenv("CI") == "true" || System.getenv("GITHUB_ACTIONS") == "true"
    repositories {
        if (ciOfficialFirst) {
            google()
            mavenCentral()
        }
        // 国内镜像（阿里云 + 腾讯云），本地优先；CI 上仅作兜底
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/public")
        maven("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/")
        if (!ciOfficialFirst) {
            google()
            mavenCentral()
        }
    }
}

rootProject.name = "Trackr"
include(":androidApp")
include(":core:designsystem")
include(":core:model")
include(":core:domain")
include(":core:testing")
include(":core:navigation")
include(":core:network")
include(":core:data")
include(":core:database")
include(":core:datastore")
// 第 17 步：业务通用组件、功能模块、根 Composable（重构计划 §2.2）
include(":core:ui")
include(":feature:bus")
include(":feature:search")
include(":feature:stop")
include(":feature:line")
include(":feature:route")
include(":feature:favorites")
include(":feature:me")
include(":composeApp")
// 第 27 步：Baseline Profile 生成器 + Macrobenchmark（要连真机跑）
include(":baselineprofile")

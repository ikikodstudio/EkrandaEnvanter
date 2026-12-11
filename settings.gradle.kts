pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
    }
}

plugins {
    // Çoklu sürüm: tek kaynak ağacından her Minecraft grubu için ayrı jar
    id("dev.kikugie.stonecutter") version "0.10.1"
    // 1.21.x için remaplı Loom'u, 26.1+ için remapsız Loom'u kendisi seçer
    id("dev.kikugie.loom-back-compat") version "0.4.3"
    // Eksik JDK'yı (ör. v0.2'de Java 21) ~/.gradle/jdks içine indirir; yönetici izni gerekmez
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        // Düğüm adı = "<mc>-<yükleyici>". v0.2'de diğer gruplar buraya eklenecek (PLAN.md §2.1).
        version("26.4-fabric", "26.4")
        version("26.3-fabric", "26.3")
        version("26.2-fabric", "26.2")
        version("26.1-fabric", "26.1")
        version("1.21.11-fabric", "1.21.11")
        version("1.21.9-fabric", "1.21.9")
        version("1.21.6-fabric", "1.21.6")
        version("1.21.4-fabric", "1.21.4")
        version("1.21.2-fabric", "1.21.2")
        version("1.21-fabric", "1.21")
        vcsVersion = "26.2-fabric"

        // Yalnızca ./test.sh gametest-max sırasında: grubun en yüksek sürümünde deneme düğümü (build.gradle.kts'e bak)
        val maxOf = providers.gradleProperty("ekranda.maxOf").orNull
        val maxMc = providers.gradleProperty("ekranda.maxMc").orNull
        if (maxOf != null && maxMc != null) version("$maxOf-max", maxMc)
    }
}

rootProject.name = "EkrandaEnvanter"

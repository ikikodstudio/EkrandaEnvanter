plugins {
    // Minecraft sürümüne göre doğru Loom türünü uygular (remaplı / remapsız)
    id("dev.kikugie.loom-back-compat")
}

version = "${sc.properties["mod.version"]}+mc${sc.current.version}"
base.archivesName = sc.properties["mod.id"]

// Sürüme özel derleme farkları (yalnızca bu dosyada ve compat/ + fabric/ paketlerinde)
val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    else -> JavaVersion.VERSION_21
}
// 26.1: Fabric API modülü fabric-key-binding-api-v1 → fabric-key-mapping-api-v1
val keyMappingModule = if (sc.current.parsed >= "26.1") "fabric-key-mapping-api-v1" else "fabric-key-binding-api-v1"

dependencies {
    // Geliştirme istemcisine yalnızca gereken Fabric API modüllerini koyar (indirme küçük kalır).
    // Oyuncu tarafında fabric.mod.json'daki "fabric-api" bağımlılığı geçerlidir.
    fun fapi(vararg modules: String) {
        for (it in modules) modImplementation(fabricApi.module(it, sc.properties["deps.fabric_api"]))
    }

    minecraft("com.mojang:minecraft:${sc.current.version}")
    // Karartılmış sürümlerde (1.21.x) Mojang adlarını uygular; 26.1+ için etkisizdir
    loomx.applyMojangMappings()

    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    fapi("fabric-api-base", "fabric-lifecycle-events-v1", "fabric-rendering-v1", keyMappingModule)

    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")

    runConfigs.all {
        preferGradleTask = true
        // Geliştirme istemcisi YALNIZCA projenin içindeki run/ klasörünü kullanır
        // (gerçek ~/Library/Application Support/minecraft klasörüne asla dokunulmaz)
        runDirectory = rootProject.file("run")
    }
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks {
    processResources {
        val props = mapOf(
            "id" to sc.properties["mod.id"],
            "name" to sc.properties["mod.name"],
            "version" to sc.properties["mod.version"],
            "minecraft" to sc.properties["mod.mc_compat"],
            "loader" to sc.properties["deps.fabric_loader_min"],
            "java" to requiredJava.majorVersion,
        )
        inputs.properties(props)
        filesMatching("fabric.mod.json") { expand(props) }
    }

    test {
        useJUnitPlatform()
    }

    // Lisansı jar'ın içine koy
    withType<Jar> {
        val name = sc.properties["mod.id"]
        inputs.property("mod_id", name)
        from(rootProject.file("LICENSE")) { rename { "${it}_$name" } }
    }

    // Bitmiş mod jar'ını kök dizindeki dist/ klasörüne kopyalar (build.sh kullanır)
    register<Copy>("collectJar") {
        group = "build"
        description = "Mod jar'ını dist/ klasörüne kopyalar"
        from(loomx.modJar.flatMap { it.archiveFile })
        into(rootProject.layout.projectDirectory.dir("dist"))
    }
}

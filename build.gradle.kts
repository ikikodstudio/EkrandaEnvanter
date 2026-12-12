plugins {
    // Minecraft sürümüne göre doğru Loom türünü uygular (remaplı / remapsız)
    id("dev.kikugie.loom-back-compat")
}

// "<düğüm>-max": grubun EN YÜKSEK Minecraft sürümünde deneme düğümü (yalnızca ./test.sh gametest-max sırasında
// settings.gradle.kts'e eklenir). Kendi kodunu derlemez; grubun en düşük sürüme karşı derlenmiş jar'ını yükler.
// Böylece oyuncunun indireceği jar'ın kendisi en yüksek sürümde denenmiş olur.
val maxOf: String? = project.name.removeSuffix("-max").takeIf { it != project.name }

// Jar adındaki sürüm aralığı (ör. 0.2.0+mc1.21-1.21.1); fabric.mod.json'daki aralık "mod.mc_compat"
// (-max düğümünün stonecutter.properties.toml'da kendi bölümü yok; düğüme özel anahtarlar orada okunmaz)
fun nodeProp(key: String): String = if (maxOf == null) sc.properties[key].toString() else "-"
version = "${sc.properties["mod.version"]}+mc${nodeProp("mod.mc_title")}"
base.archivesName = sc.properties["mod.id"]

if (maxOf != null) {
    // Ana kod derlenmez ve kaynak dosyası paketlenmez: mod, yukarıdaki jar'dan gelir
    tasks.named("compileJava") { enabled = false }
    tasks.named("processResources") { enabled = false }
}

// Sürüme özel derleme farkları (yalnızca bu dosyada ve compat/ + fabric/ paketlerinde)
val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    else -> JavaVersion.VERSION_21
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    // Karartılmış sürümlerde (1.21.x) Mojang adlarını uygular; 26.1+ için etkisizdir
    loomx.applyMojangMappings()

    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    // Tam Fabric API: fabric.mod.json "fabric-api" kimliğine bağlı ve oyuncuda da tam paket bulunur.
    // (Tek tek modül eklemek geliştirme istemcisinde "fabric-api missing" hatası verir.)
    // -max düğümünde o sürümün kendi Fabric API'si (test.sh -Pekranda.maxFabricApi ile verir)
    val fabricApi = if (maxOf != null) providers.gradleProperty("ekranda.maxFabricApi").get()
                    else nodeProp("deps.fabric_api")
    modImplementation("net.fabricmc.fabric-api:fabric-api:$fabricApi")
    if (maxOf != null) {
        // Grubun dağıtılacak jar'ı (önce test.sh derler). 1.21.x'te Loom onu Mojang adlarına çevirir;
        // oyuncunun oyununda Fabric Loader'ın yaptığı da budur.
        // -Pekranda.modJar: başka bir jar (./test.sh gorunus: v0.2.0 jar'ı, görüntü karşılaştırması için)
        val modJar = providers.gradleProperty("ekranda.modJar").orNull?.let { file(it) }
            ?: rootProject.file("versions/$maxOf/build/libs").listFiles()
                ?.singleOrNull { it.name.endsWith(".jar") && !it.name.endsWith("-sources.jar") }
            ?: error("versions/$maxOf/build/libs içinde tek bir mod jar'ı bekleniyordu; önce :$maxOf:build çalıştır")
        modImplementation(files(modJar))
    }
    // Birlikte test (./test.sh gametest-birlikte): git'e girmeyen yan-modlar/ klasöründeki jar'lar (Ekranda Büyüler
    // 0.2.0) yalnızca -Pekranda.yanModlar=true ile yüklenir; jar'a girmez
    if (providers.gradleProperty("ekranda.yanModlar").orNull == "true") {
        modLocalRuntime(fileTree(rootProject.file("yan-modlar")) { include("*.jar") })
    }

    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// İstemci oyun testi (./test.sh gametest): src/gametest/ kaynak kümesi, runClientGameTest görevi.
// Kendi geçici dünyasını build/run/clientGameTest altında kurar; run/ ve gerçek Minecraft klasörüne dokunmaz.
fabricApi {
    configureTests {
        createSourceSet = true
        modId = "ekrandaenvanter-gametest"
        enableGameTests = false        // sunucu tarafı oyun testi yok
        enableClientGameTests = true
        eula = false                   // EULA kullanıcı adına kabul edilmez (tek oyunculu testte gerekmez)
    }
}

// ./test.sh gorunus: v0.2.0 jar'ı ve şimdiki jar aynı testlerle (yeni ObjectShare testi hariç); her görüntünün yanına
// aynı karede paneller kapalı bir görüntü de çekilir (gametest/ScreenshotAreas), görüntüler karşılaştırılır
val appearanceRun = providers.gradleProperty("ekranda.gorunus").orNull == "true"

// 1.21–1.21.3'te Fabric'in oyun testi API'si yok: yerine gametest/legacy düzeneği derlenir (ikisi birden derlenmez)
val legacyGameTest = sc.current.parsed < "1.21.4"
sourceSets.named("gametest") {
    java {
        if (legacyGameTest) {
            exclude("**/gametest/*Test.java", "**/gametest/TestEffects.java", "**/gametest/compat/TestCompat.java")
        } else {
            exclude("**/gametest/legacy/**", "**/gametest/compat/LegacyCompat.java")
        }
    }
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")

    runConfigs.all {
        preferGradleTask = true
    }
    // Geliştirme istemcisi YALNIZCA projenin içindeki run/ klasörünü kullanır
    // (gerçek ~/Library/Application Support/minecraft klasörüne asla dokunulmaz).
    // DİKKAT: bunu runConfigs.all ile verme. Oyun testi (clientGameTest) kendi klasörünü
    // (build/run/clientGameTest) her çalıştırmada SİLER; run/ verilirse run/ silinir.
    runConfigs.named("client") {
        runDirectory = rootProject.file("run")
    }
    // Oyun testinde mod yüklenemezse (ör. sürüm aralığı tutmuyor) Loader hata penceresi açıp beklemesin, çıksın
    runConfigs.matching { it.name == "clientGameTest" }.configureEach {
        vmArg("-Dfabric.noGui=true")
        // ./test.sh gorunus kipi (bkz. appearanceRun); eski düzenek ve ScreenshotAreas bu özelliği okur
        if (appearanceRun) vmArg("-Dekranda.gorunus=true")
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
            "minecraft" to nodeProp("mod.mc_compat"),
            "loader" to nodeProp("deps.fabric_loader_min"),
            "java" to requiredJava.majorVersion,
            // Mixin yalnızca 1.21–1.21.3'te (fabric/mixin/GuiMixin); diğer sürümlerde liste boş
            "mixins" to if (sc.current.parsed < "1.21.4") "\"GuiMixin\"" else "",
        )
        inputs.properties(props)
        filesMatching(listOf("fabric.mod.json", "ekrandaenvanter.mixins.json")) { expand(props) }
    }

    named<ProcessResources>("processGametestResources") {
        val tests = (listOf("HudLeakTest", "PanelScreenshotTest", "SettingsScreenTest")
                + (if (appearanceRun) listOf() else listOf("DrawnShareTest")))
            .joinToString(", ") { "\"com.ikikodstudio.ekrandaenvanter.gametest.$it\"" }
        // preLaunch: yalnızca testte, test penceresi öne gelmesin (gametest/WindowFocusSetup + mixin/WindowFocusMixin)
        val preLaunch = "\"preLaunch\": [\"com.ikikodstudio.ekrandaenvanter.gametest.WindowFocusSetup\"], "
        val entrypoints = preLaunch + if (legacyGameTest)
            "\"client\": [\"com.ikikodstudio.ekrandaenvanter.gametest.legacy.LegacyTestRunner\"]"
        else "\"fabric-client-gametest\": [$tests]"
        inputs.property("entrypoints", entrypoints)
        filesMatching("fabric.mod.json") { expand("entrypoints" to entrypoints) }
    }

    test {
        useJUnitPlatform()
        // Testlerin yazdığı günlükler kaynak ağacına değil build/ altına gitsin
        val testRunDir = layout.buildDirectory.dir("test-run")
        workingDir = testRunDir.get().asFile
        doFirst { testRunDir.get().asFile.mkdirs() }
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

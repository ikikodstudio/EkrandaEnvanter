package com.ikikodstudio.ekrandaenvanter.gametest;

/** Testlerin ortak örnek eşyaları (Fabric oyun testi ve 1.21–1.21.3 düzeneği). */
public final class TestItems {
    private TestItems() {}

    /** Ana envanter (inventory.0–26 = yuva 9–35). null = boş bırak; ortadaki yuva (13) dolu. */
    public static final String[] INVENTORY = {
        "minecraft:diamond 64", "minecraft:oak_log 32", "minecraft:iron_pickaxe[minecraft:damage=200]",
        "minecraft:cooked_beef 12", "minecraft:arrow 48", "minecraft:torch 64", null,
        "minecraft:potion[minecraft:potion_contents={potion:\"minecraft:swiftness\"}]", "minecraft:ender_pearl 16",
        "minecraft:cobblestone 64", "minecraft:golden_apple 3", "minecraft:bow", "minecraft:shield[minecraft:damage=120]",
        "minecraft:redstone 30", null, "minecraft:bread 20", "minecraft:water_bucket", "minecraft:enchanted_golden_apple",
        "minecraft:glass 64", null, "minecraft:lantern 8", "minecraft:spyglass", "minecraft:compass",
        "minecraft:emerald 20", "minecraft:oak_planks 64", null, "minecraft:netherite_ingot 2",
    };

    /** Sızıntı testi: her üç yuvadan birine eşya (inventory.0, 3, 6, …). */
    public static final String[] LEAK_INVENTORY = {"minecraft:diamond 64", "minecraft:oak_log 32", "minecraft:arrow 48",
            "minecraft:torch 64", "minecraft:redstone 30", "minecraft:bread 20", "minecraft:emerald 20", "minecraft:glass 64"};

    /** Ayar ekranı testi: her iki yuvadan birine eşya (inventory.1, 3, 5, …). */
    public static final String[] SETTINGS_INVENTORY = {"minecraft:diamond 64", "minecraft:oak_log 32", "minecraft:arrow 48",
            "minecraft:torch 64", "minecraft:redstone 30", "minecraft:bread 20", "minecraft:emerald 20", "minecraft:glass 64",
            "minecraft:golden_apple 3", "minecraft:cobblestone 64", "minecraft:compass"};
}

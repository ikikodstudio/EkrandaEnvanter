stonecutter active "26.2-fabric"

stonecutter parameters {
    replacements {
        // 1.21.11: Mojang adlarında ResourceLocation → Identifier oldu
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
        }
    }
}

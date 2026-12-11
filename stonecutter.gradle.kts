stonecutter active "26.2-fabric"

stonecutter parameters {
    replacements {
        // 1.21.11: Mojang adlarında ResourceLocation → Identifier oldu
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
        }
        // 26.1: GuiGraphics → GuiGraphicsExtractor (yöntem adları da değişti; onlar compat/ içinde koşullu)
        string(current.parsed >= "26.1") {
            replace("GuiGraphics", "GuiGraphicsExtractor")
        }
    }
}

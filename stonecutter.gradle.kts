plugins {
    id("dev.kikugie.stonecutter")
}
stonecutter active "26.4.1"

stonecutter parameters {
    // Sources are written against the newest version, these replacements restore the names used before `version`
    fun renamed(version: String, new: String, old: String) = replacements.regex(current.parsed < version) {
        replace("\\b${Regex.escape(new)}\\b", old, "\\b${Regex.escape(old)}\\b", new)
    }

    renamed("26.3", "Type.KEYBOARD", "Type.KEYSYM")

    replacements.regex(current.parsed < "26.2") {
        replace("""\.gui\.setScreen\(""", ".setScreen(", """(?<!\.gui)\.setScreen\(""", ".gui.setScreen(")
        replace("""\.gui\.screen\(\)""", ".screen", """(?<=client|getInstance\(\))\.screen\b(?!\()""", ".gui.screen()")
    }

    renamed("26.1", "GuiGraphicsExtractor", "GuiGraphics")
    renamed("26.1", "context.text", "context.drawString")
    renamed("26.1", "extractBackground", "renderBackground")
    renamed("26.1", "super.extractRenderState", "super.render")
    renamed("26.1", "void extractRenderState", "void render")
    renamed("26.1", "client.keymapping", "client.keybinding")
    renamed("26.1", "KeyMappingHelper", "KeyBindingHelper")
    renamed("26.1", "registerKeyMapping", "registerKeyBinding")

    renamed("1.21.11", "Identifier", "ResourceLocation")
}
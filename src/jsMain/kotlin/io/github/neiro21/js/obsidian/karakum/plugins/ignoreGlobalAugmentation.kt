package io.github.neiro21.js.obsidian.karakum.plugins

import io.github.sgrishchenko.karakum.extension.Plugin
import io.github.sgrishchenko.karakum.extension.createPlugin
import js.numbers.contains
import js.reflect.invoke
import typescript.ast.ModuleDeclaration
import typescript.ast.NodeFlags
import typescript.ast.`is`.isModuleDeclaration
import kotlin.js.unsafeCast

val ignoreGlobalAugmentation: Plugin = createPlugin { node, _, next ->
    if (isModuleDeclaration(node)) {
        val moduleDecl = node.unsafeCast<ModuleDeclaration>()
        val isGlobalAugmentation = (moduleDecl.flags.contains(NodeFlags.GlobalAugmentation)
                || moduleDecl.name.getText() == "global")

        if (isGlobalAugmentation) {
            return@createPlugin ""
        }
    }

    next(node)
}

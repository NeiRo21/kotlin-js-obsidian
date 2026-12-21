package io.github.neiro21.js.obsidian.karakum.plugins

import io.github.sgrishchenko.karakum.extension.Plugin
import io.github.sgrishchenko.karakum.extension.createPlugin
import js.reflect.invoke
import typescript.ast.TypeAliasDeclaration
import typescript.ast.`is`.isTypeAliasDeclaration
import typescript.ast.`is`.isUnionTypeNode

val addUnionCompanionObject: Plugin = createPlugin { node, _, next ->
    val result = next(node)

    if (isTypeAliasDeclaration(node)) {
        val typeAlias = node.unsafeCast<TypeAliasDeclaration>()

        if (
            isUnionTypeNode(typeAlias.type) &&
            result.contains("sealed") &&
            result.contains("external interface") &&
            !result.contains("companion object")
        ) {
            return@createPlugin if (result.trimEnd().endsWith("}")) {
                // Interface already has a body block { ... } -> insert companion object before closing brace
                val lastBrace = result.lastIndexOf('}')
                buildString {
                    append(result.substring(0, lastBrace))
                    appendLine("    companion object")
                    append(result.substring(lastBrace))
                }
            } else {
                // Interface has no body block -> append { companion object }
                "${result.trimEnd()} {\n    companion object\n}\n"
            }
        }
    }

    result
}

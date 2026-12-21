package io.github.neiro21.js.obsidian.karakum.inheritanceModifiers

import io.github.sgrishchenko.karakum.extension.match
import io.github.sgrishchenko.karakum.extension.plugins.typeScriptServiceKey
import io.github.sgrishchenko.karakum.extension.resolve
import js.reflect.invoke
import typescript.ast.ClassDeclaration
import typescript.ast.InterfaceDeclaration
import typescript.ast.MethodDeclaration
import typescript.ast.MethodSignature
import typescript.ast.ModifierLike
import typescript.ast.NodeArray
import typescript.ast.PropertyDeclaration
import typescript.ast.PropertySignature
import typescript.ast.SyntaxKind
import typescript.ast.`is`.isClassDeclaration
import typescript.ast.`is`.isInterfaceDeclaration
import typescript.ast.`is`.isMethodDeclaration
import typescript.ast.`is`.isMethodSignature
import typescript.ast.`is`.isPropertyDeclaration
import typescript.ast.`is`.isPropertySignature

val addOverrideModifier = resolve(
    "override" to match {
        match { node, context ->
            val isStaticOrPrivate = when {
                isMethodDeclaration(node) -> node
                    .unsafeCast<MethodDeclaration>()
                    .modifiers
                    .let { hasStaticOrPrivate(it) }

                isPropertyDeclaration(node) -> node
                    .unsafeCast<PropertyDeclaration>()
                    .modifiers
                    .let { hasStaticOrPrivate(it) }

                else -> false
            }
            if (isStaticOrPrivate) {
                return@match false
            }

            val parent = node.parent
            val name = when {
                isMethodDeclaration(node) -> node.unsafeCast<MethodDeclaration>().name
                isMethodSignature(node) -> node.unsafeCast<MethodSignature>().name
                isPropertyDeclaration(node) -> node.unsafeCast<PropertyDeclaration>().name
                isPropertySignature(node) -> node.unsafeCast<PropertySignature>().name
                else -> null
            }
            val heritageClauses = when {
                isClassDeclaration(parent) -> parent.unsafeCast<ClassDeclaration>().heritageClauses
                isInterfaceDeclaration(parent) -> parent.unsafeCast<InterfaceDeclaration>().heritageClauses
                else -> null
            }

            name != null && heritageClauses != null && context
                .lookupService(typeScriptServiceKey)
                ?.program
                ?.getTypeChecker()
                ?.let { typeChecker -> heritageClauses
                    .flatMap { it.types.asList() }
                    .any {
                        typeChecker
                            .getTypeAtLocation(it)
                            .getProperty(name.getText()) != null
                    }
                }
                    ?: false
        }
    })

private fun hasStaticOrPrivate(modifiers: NodeArray<ModifierLike>?): Boolean = modifiers
    ?.any {
        it.kind == SyntaxKind.StaticKeyword || it.kind == SyntaxKind.PrivateKeyword
    } == true

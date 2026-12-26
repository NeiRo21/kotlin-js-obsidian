package wrappergen.inheritanceModifiers

import io.github.sgrishchenko.karakum.extension.match
import io.github.sgrishchenko.karakum.extension.resolve
import js.reflect.invoke
import typescript.ast.ClassDeclaration
import typescript.ast.SyntaxKind
import typescript.ast.`is`.isClassDeclaration

val addOpenClassModifier = resolve(
    "open" to match {
        match { node, _ -> isClassDeclaration(node) &&
                node.unsafeCast<ClassDeclaration>().modifiers?.any {
                    it.kind == SyntaxKind.AbstractKeyword
                } != true
        }
    }
)

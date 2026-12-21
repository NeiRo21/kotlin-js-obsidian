package io.github.neiro21.js.obsidian.karakum

import io.github.neiro21.js.obsidian.karakum.inheritanceModifiers.addOpenModifier
import io.github.neiro21.js.obsidian.karakum.inheritanceModifiers.addOverrideModifier
import io.github.neiro21.js.obsidian.karakum.plugins.addUnionCompanionObject
import io.github.neiro21.js.obsidian.karakum.plugins.ignoreGlobalAugmentation
import io.github.sgrishchenko.karakum.configuration.NamespaceStrategy
import io.github.sgrishchenko.karakum.configuration.ignore
import io.github.sgrishchenko.karakum.extension.plugins.configurable.NumberPlugin
import io.github.sgrishchenko.karakum.generate
import js.array.ReadonlyArray
import typescript.sync.CompilerOptions

suspend fun main(args: ReadonlyArray<String>) {
    generate(args) {
        plugins = listOf(
            NumberPlugin(defaultNumberType = "Int"),
            ignoreGlobalAugmentation,
            addUnionCompanionObject,
        )

        input = listOf("*.d.ts")
        ignoreInput = listOf("**/lib.es*.d.ts")

        isolatedOutputPackage = true
        compilerOptions = CompilerOptions(
            noLib = true,
            lib = emptyArray(),
        )
        namespaceStrategy = mapOf(
            "global" to NamespaceStrategy.ignore
        )
        packageNameMapper = mapOf(
            "(.*)" to "io.github.neiro21.js.$1",
        )
        importInjector = mapOf(
            ".*" to listOf(
                "js.array.ReadonlyArray",
                "js.array.Tuple2",
                "js.buffer.ArrayBuffer",
                "js.function.JsFunction",
                "js.objects.Record",
                "js.objects.ReadonlyRecord",
                "js.promise.Promise",
                "js.void.Void",
                "web.cssom.CSSStyleDeclaration",
                "web.dom.NonElementParentNode",
                "web.dom.ParentNode",
                "web.events.AddEventListenerOptions",
                "web.events.Event",
                "web.html.HTMLButtonElement",
                "web.html.HTMLDivElement",
                "web.html.HTMLElement",
                "web.html.HTMLInputElement",
                "web.html.HTMLSelectElement",
                "web.html.HTMLSpanElement",
                "web.keyboard.KeyboardEvent",
                "web.mouse.MouseEvent",
                "web.touch.TouchEvent",
                "web.xhr.XMLHttpRequest",
            )
        )
        inheritanceModifiers = listOf(
            addOverrideModifier,
            addOpenModifier,
        )
    }
}
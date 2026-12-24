package com.wingedsheep.sdk.surface

import com.wingedsheep.sdk.scripting.text.TextReplaceable
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import kotlin.reflect.full.declaredFunctions

/**
 * A text-changing effect (Artificial Evolution, Mind Bend) rewrites a card by asking each SDK type to
 * rewrite its children, and [TextReplaceable]'s default is "nothing to rewrite". A type that holds a
 * filter, amount, condition or nested effect and forgets to override it is silently left unchanged:
 * "can't be blocked by Elves" keeps saying Elves. This makes forgetting fail.
 */
class TextReplacementCoverageTest : FunSpec({

    test("every SDK type that holds replaceable text rewrites it") {
        val forgotten = SdkSurface.leaves.map { it.type }
            .filter { TextReplaceable::class.java.isAssignableFrom(it) && holdsReplaceableText(it) }
            .filterNot(::rewritesItsText)
            .map { it.simpleName }
            .sorted()
        withClue("Override applyTextReplacement on: ${forgotten.joinToString()}") { forgotten.shouldBeEmpty() }
    }
})

private fun holdsReplaceableText(type: Class<*>) = type.declaredFields
    .filterNot { java.lang.reflect.Modifier.isStatic(it.modifiers) }
    .any { TextReplaceable::class.java.isAssignableFrom(it.type) }

/** Kotlin reflection, because the class file also carries a forwarder to the interface's default. */
private fun rewritesItsText(type: Class<*>) =
    type.kotlin.declaredFunctions.any { it.name == "applyTextReplacement" }

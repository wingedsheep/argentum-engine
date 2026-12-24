package com.wingedsheep.rules.coverage

import com.wingedsheep.rules.support.RulesTest
import com.wingedsheep.sdk.core.Keyword
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import java.io.File

/**
 * Keeps the suite complete and free of duplicates: every keyword is specified, and in one place.
 * (That every other building block is used by some test is [Vocabulary]'s job, checked after a full run.)
 */
class SuiteCoverageTest : FunSpec({

    val homes = specClasses().flatMap { spec ->
        (spec.getDeclaredConstructor().newInstance() as RulesTest).keywords.map { it to spec.simpleName }
    }.groupBy({ it.first }, { it.second })

    test("every keyword has a home") {
        (Keyword.entries.map { it.displayName } - homes.keys - NOTHING_TO_TEST.keys.map { it.displayName }.toSet())
            .shouldBeEmpty()
    }

    test("no keyword has two homes") {
        homes.filterValues { it.size > 1 }.entries.shouldBeEmpty()
    }
}) {
    companion object {
        /** Keywords the engine attaches no behaviour to, each with the reason. */
        val NOTHING_TO_TEST = mapOf(
            Keyword.FATEFUL_BITE to "an ability word (CR 207.2c): italic flavour with no rules meaning",
            Keyword.FADING to "not implemented: the SDK can name it, but there is no fade counter and no card has it",
        )

        /** Every [RulesTest] on the test classpath. */
        fun specClasses(): List<Class<*>> {
            val root = File(RulesTest::class.java.protectionDomain.codeSource.location.toURI())
            return root.walk().filter { it.name.endsWith("Test.class") }
                .map { Class.forName(it.relativeTo(root).path.removeSuffix(".class").replace(File.separatorChar, '.')) }
                .filter { RulesTest::class.java.isAssignableFrom(it) && it != RulesTest::class.java }
                .toList()
        }
    }
}

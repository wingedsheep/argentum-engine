package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.DeckSynergy
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan

/**
 * Poison is a deck plan, not a keyword: infect damage only wins at ten counters, so infect
 * creatures, poison grants and "target opponent gets a poison counter" feed the
 * [SynergyAxis.POISON] axis, and infect creatures, proliferate and corrupted cash it in — the
 * drafter and deck builder pair Plague Stinger with Tine Shrike instead of reading each as a lone
 * flyer.
 */
class PoisonSynergyAxisAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    private fun axes(name: String) = SynergyAxes.of(intents.definition(name)!!)

    init {
        test("infect creatures feed and reward the poison axis, so two of them share it") {
            for (name in listOf("Plague Stinger", "Tine Shrike", "Priests of Norn", "Glistener Elf")) {
                withClue(name) {
                    axes(name).feeds shouldContain SynergyAxis.POISON
                    axes(name).rewards shouldContain SynergyAxis.POISON
                }
            }
            axes("Plague Stinger").sharedWith(axes("Tine Shrike")) shouldContain SynergyAxis.POISON
        }

        test("an infect pair scores as a fed deck plan") {
            val pair = DeckSynergy.fedPayoffs(listOf(axes("Plague Stinger"), axes("Tine Shrike")))
            val lone = DeckSynergy.fedPayoffs(listOf(axes("Plague Stinger"), axes("Serra Angel")))
            withClue("infect beside infect is fed; beside a plain flyer it is not") {
                pair shouldBeGreaterThan lone
            }
        }

        test("granting infect and giving an opponent poison counters feed the axis") {
            axes("Triumph of the Hordes").feeds shouldContain SynergyAxis.POISON
            axes("Persuasive Interrogators").feeds shouldContain SynergyAxis.POISON
            axes("Prosthetic Injector").feeds shouldContain SynergyAxis.POISON
            withClue("an animate that grants infect (Inkmoth Nexus) is a poison source") {
                axes("Inkmoth Nexus").feeds shouldContain SynergyAxis.POISON
            }
        }

        test("proliferate and corrupted reward the axis") {
            axes("Spread the Sickness").rewards shouldContain SynergyAxis.POISON
            axes("Viridian Betrayers").rewards shouldContain SynergyAxis.POISON
        }

        test("a creature with no poison plan stays off the axis") {
            axes("Serra Angel").feeds shouldNotContain SynergyAxis.POISON
            axes("Serra Angel").rewards shouldNotContain SynergyAxis.POISON
        }
    }
}

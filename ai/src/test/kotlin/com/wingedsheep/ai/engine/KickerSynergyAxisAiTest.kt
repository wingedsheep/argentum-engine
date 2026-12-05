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
 * "Whenever you cast a kicked spell" is dead without kicker cards to cast: kicker and multikicker
 * cards feed the [SynergyAxis.KICKER] axis and kicked-spell cast triggers cash it in, so the drafter
 * and deck builder pair Rumbling Aftershocks with Burst Lightning instead of reading it as a lone
 * enchantment.
 */
class KickerSynergyAxisAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    private fun axes(name: String) = SynergyAxes.of(intents.definition(name)!!)

    init {
        test("kicker and multikicker cards feed the kicker axis") {
            for (name in listOf("Burst Lightning", "Comet Storm")) {
                withClue(name) { axes(name).feeds shouldContain SynergyAxis.KICKER }
            }
        }

        test("kicked-spell cast triggers reward the axis, yours or any player's") {
            for (name in listOf("Rumbling Aftershocks", "Coralhelm Chronicler", "Saproling Infestation")) {
                withClue(name) { axes(name).rewards shouldContain SynergyAxis.KICKER }
            }
        }

        test("a kicker payoff beside a kicker card scores as a fed deck plan") {
            val fed = DeckSynergy.fedPayoffs(listOf(axes("Rumbling Aftershocks"), axes("Burst Lightning")))
            val unfed = DeckSynergy.fedPayoffs(listOf(axes("Rumbling Aftershocks"), axes("Serra Angel")))
            fed shouldBeGreaterThan unfed
        }

        test("offspring, bargain and a flash-timing unlock are not kicker") {
            for (name in listOf("Pawpatch Recruit", "Torch the Tower", "Ghitu Fire", "Serra Angel")) {
                withClue(name) { axes(name).feeds shouldNotContain SynergyAxis.KICKER }
            }
        }
    }
}

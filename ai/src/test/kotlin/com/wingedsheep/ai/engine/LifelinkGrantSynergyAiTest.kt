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
 * "Creatures you control have double strike and lifelink" (True Conviction), "equipped creature has
 * lifelink" (Loxodon Warhammer): our creatures' hits gain us life, as a printed lifelinker's do, so
 * the static grant feeds [SynergyAxis.LIFEGAIN] — the drafter and deck builder pair it with a
 * lifegain payoff (Ajani's Pridemate) instead of reading it as a lone anthem.
 */
class LifelinkGrantSynergyAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    private fun axes(name: String) = SynergyAxes.of(intents.definition(name)!!)

    init {
        test("a static lifelink grant to our creatures feeds the lifegain axis") {
            axes("True Conviction").feeds shouldContain SynergyAxis.LIFEGAIN
            axes("Loxodon Warhammer").feeds shouldContain SynergyAxis.LIFEGAIN
            axes("Bonesplitter").feeds shouldNotContain SynergyAxis.LIFEGAIN
        }

        test("Ajani's Pridemate beside True Conviction scores as a fed deck plan") {
            val fed = DeckSynergy.fedPayoffs(listOf(axes("Ajani's Pridemate"), axes("True Conviction")))
            val lone = DeckSynergy.fedPayoffs(listOf(axes("Ajani's Pridemate"), axes("Bonesplitter")))
            withClue("the lifegain payoff is fed by the lifelink grant, not by a plain Equipment") {
                fed shouldBeGreaterThan lone
            }
        }
    }
}

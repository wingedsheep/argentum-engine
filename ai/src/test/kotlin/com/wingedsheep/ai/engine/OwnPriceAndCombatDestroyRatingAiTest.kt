package com.wingedsheep.ai.engine

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe

/**
 * How the draft rating prices it: what an ability costs its own controller is no payoff ("this creature deals 7 damage to you",
 * "exile this card"), and what it does after a delay is one ("destroy that creature at end of combat").
 */
class OwnPriceAndCombatDestroyRatingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name) ?: error("$name is not registered")
    private fun triggerValue(name: String) =
        LimitedCardRater.effectValue(card(name).script.triggeredAbilities.single().effect)

    init {
        test("damage a creature deals to its own controller is a price, not a clock on a player") {
            triggerValue("Liege of the Pit") shouldBeLessThan 0.0
        }

        test("a card exiling itself from the graveyard removes nothing") {
            triggerValue("Cyclopean Giant") shouldBe 0.0
        }

        test("destroying the creature it fought at end of combat is worth a rating term") {
            listOf("Gorgon Recluse", "Thicket Basilisk").forEach { withClue(it) { triggerValue(it) shouldBeGreaterThan 0.5 } }
        }

        test("exchanging life totals is worth more than a small life gain") {
            LimitedCardRater.effectValue(card("Magus of the Mirror").script.activatedAbilities.single().effect) shouldBeGreaterThan 0.5
        }
    }
}

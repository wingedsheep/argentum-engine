package com.wingedsheep.ai.engine

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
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

        test("the same damage to each opponent in a loop stays a clock, and to every player is even") {
            val loop = { players: Player -> Effects.ForEachPlayer(players, Effects.DealDamage(3, EffectTarget.Controller)) }
            LimitedCardRater.effectValue(loop(Player.EachOpponent)) shouldBeGreaterThan 0.0
            LimitedCardRater.effectValue(loop(Player.Each)) shouldBe 0.0
            withClue("Stormbreath Dragon's monstrous damage") { triggerValue("Stormbreath Dragon") shouldBeGreaterThan 0.0 }
        }

        test("destroying our own launched creature at end of turn is Stone Giant's price, not removal") {
            LimitedCardRater.effectValue(card("Stone Giant").script.activatedAbilities.single().effect) shouldBeLessThan 0.5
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

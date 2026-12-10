package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.GameObjectFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Enchanted Evening — "All permanents are enchantments in addition to their other types."
 *
 * Pins that every permanent on both sides (lands, creatures, the card itself) gains the enchantment
 * type while keeping its own, that a card in hand doesn't, and that the grant is real for game
 * rules: Naturalize ("target artifact or enchantment") can destroy an opponent's creature.
 */
class EnchantedEveningScenarioTest : ScenarioTestBase() {

    init {
        context("Enchanted Evening") {

            test("all permanents are enchantments in addition to their other types; cards in hand aren't") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Enchanted Evening")
                    .withCardOnBattlefield(2, "Centaur Courser")
                    .withLandsOnBattlefield(1, "Forest", 1)
                    .withCardInHand(2, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val projected = game.state.projectedState
                val evening = game.findPermanent("Enchanted Evening")!!
                val courser = game.findPermanent("Centaur Courser")!!
                val forest = game.findPermanent("Forest")!!

                withClue("the creature is an enchantment creature") {
                    projected.hasType(courser, "ENCHANTMENT") shouldBe true
                    projected.isCreature(courser) shouldBe true
                }
                withClue("the land is an enchantment land") {
                    projected.hasType(forest, "ENCHANTMENT") shouldBe true
                    projected.hasType(forest, "LAND") shouldBe true
                }
                projected.hasType(evening, "ENCHANTMENT") shouldBe true

                val bearsInHand = game.state.getHand(game.player2Id).first()
                withClue("a card in hand isn't a permanent, so it gains nothing") {
                    PredicateEvaluator(cardRegistry = null).matches(
                        game.state, projected, bearsInHand, GameObjectFilter.Enchantment,
                        PredicateContext(controllerId = game.player2Id),
                    ) shouldBe false
                }
            }

            test("Naturalize can destroy an opponent's creature") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Enchanted Evening")
                    .withCardOnBattlefield(2, "Centaur Courser")
                    .withCardInHand(1, "Naturalize")
                    .withLandsOnBattlefield(1, "Forest", 2)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val courser = game.findPermanent("Centaur Courser")!!
                game.castSpell(1, "Naturalize", courser).error shouldBe null
                game.resolveStack()

                game.isOnBattlefield("Centaur Courser") shouldBe false
                game.isInGraveyard(2, "Centaur Courser") shouldBe true
            }
        }
    }
}

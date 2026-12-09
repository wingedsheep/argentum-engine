package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

/**
 * Duergar Hedge-Mage (EVE #137) — "When this creature enters, if you control two or more Mountains,
 * you may destroy target artifact. When this creature enters, if you control two or more Plains,
 * you may destroy target enchantment."
 *
 * The Hedge-Mage cycle's template: two independent intervening-if ETB triggers keyed to a basic land
 * type count, each optional. Proves both fire with two of each land type, that "you may" can be
 * declined, and that a trigger whose land count isn't met never goes on the stack.
 */
class DuergarHedgeMageScenarioTest : ScenarioTestBase() {

    private fun board(mountains: Int, plains: Int): TestGame {
        val builder = scenario()
            .withPlayers("Player", "Opponent")
            .withCardInHand(1, "Duergar Hedge-Mage")
            .withCardOnBattlefield(2, "Millstone")
            .withCardOnBattlefield(2, "Glorious Anthem")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        if (mountains > 0) builder.withLandsOnBattlefield(1, "Mountain", mountains)
        if (plains > 0) builder.withLandsOnBattlefield(1, "Plains", plains)
        val filler = 3 - mountains - plains
        if (filler > 0) builder.withLandsOnBattlefield(1, "Island", filler)
        return builder.build()
    }

    /**
     * Casts the Hedge-Mage and answers every decision its triggers raise: each target prompt picks
     * whichever of [candidates] it offers, each "you may" gets [accept]. Returns the target prompts'
     * legal-target lists, in the order they were asked.
     */
    private fun TestGame.castAndAnswer(candidates: List<EntityId>, accept: Boolean): List<List<EntityId>> {
        val cast = castSpell(1, "Duergar Hedge-Mage")
        withClue("Casting should succeed: ${cast.error}") { cast.error shouldBe null }
        val prompts = mutableListOf<List<EntityId>>()
        var guard = 0
        resolveStack()
        while (guard++ < 20) {
            when (val decision = getPendingDecision()) {
                is ChooseTargetsDecision -> {
                    val legal = decision.legalTargets[0].orEmpty()
                    prompts += legal
                    selectTargets(listOf(legal.first { it in candidates })).error shouldBe null
                }
                is YesNoDecision -> answerYesNo(accept).error shouldBe null
                null -> if (state.stack.isEmpty()) break
                else -> error("Unexpected decision: $decision")
            }
            resolveStack()
        }
        return prompts
    }

    init {
        context("Duergar Hedge-Mage") {

            test("with two Mountains and two Plains, destroys an artifact and an enchantment") {
                val game = board(mountains = 2, plains = 2)
                val axe = game.findPermanent("Millstone")!!
                val anthem = game.findPermanent("Glorious Anthem")!!

                val prompts = game.castAndAnswer(listOf(axe, anthem), accept = true)

                withClue("Both triggers ask for a target") { prompts.size shouldBe 2 }
                withClue("Artifact destroyed") { game.isInGraveyard(2, "Millstone") shouldBe true }
                withClue("Enchantment destroyed") { game.isInGraveyard(2, "Glorious Anthem") shouldBe true }
                game.isOnBattlefield("Duergar Hedge-Mage") shouldBe true
            }

            test("both abilities are optional — declining leaves the targets alone") {
                val game = board(mountains = 2, plains = 2)
                val axe = game.findPermanent("Millstone")!!
                val anthem = game.findPermanent("Glorious Anthem")!!

                game.castAndAnswer(listOf(axe, anthem), accept = false)

                game.isOnBattlefield("Millstone") shouldBe true
                game.isOnBattlefield("Glorious Anthem") shouldBe true
            }

            test("with only one Mountain, the artifact trigger never goes on the stack") {
                val game = board(mountains = 1, plains = 2)
                val axe = game.findPermanent("Millstone")!!
                val anthem = game.findPermanent("Glorious Anthem")!!

                val prompts = game.castAndAnswer(listOf(axe, anthem), accept = true)

                withClue("Only the Plains trigger asks for a target, and it offers only the enchantment") {
                    prompts.size shouldBe 1
                    prompts.single() shouldContainExactly listOf(anthem)
                }
                withClue("Artifact survives") { game.isOnBattlefield("Millstone") shouldBe true }
                withClue("Enchantment destroyed") { game.isInGraveyard(2, "Glorious Anthem") shouldBe true }
            }

            test("with fewer than two of either land type, neither trigger fires") {
                val game = board(mountains = 1, plains = 1)
                val axe = game.findPermanent("Millstone")!!
                val anthem = game.findPermanent("Glorious Anthem")!!

                val prompts = game.castAndAnswer(listOf(axe, anthem), accept = true)

                prompts.size shouldBe 0
                game.isOnBattlefield("Millstone") shouldBe true
                game.isOnBattlefield("Glorious Anthem") shouldBe true
            }
        }
    }
}

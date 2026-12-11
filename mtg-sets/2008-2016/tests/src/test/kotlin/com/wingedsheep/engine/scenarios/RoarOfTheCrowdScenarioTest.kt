package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Roar of the Crowd — "Choose a creature type. Roar of the Crowd deals damage to any target equal
 * to the number of permanents you control of the chosen type."
 *
 * The target is chosen on cast and the type on resolution; the count covers every permanent the
 * caster controls of that type — creatures, changelings and kindred non-creature permanents — but
 * not the opponent's.
 */
class RoarOfTheCrowdScenarioTest : ScenarioTestBase() {
    init {
        test("deals damage to a player equal to permanents you control of the chosen type, kindred included") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Roar of the Crowd")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardOnBattlefield(1, "Raging Goblin")
                .withCardOnBattlefield(1, "Raging Goblin")
                .withCardOnBattlefield(1, "Changeling Berserker")
                .withCardOnBattlefield(1, "Boggart Shenanigans")
                .withCardOnBattlefield(1, "Hill Giant")
                // The opponent's Goblin must not count.
                .withCardOnBattlefield(2, "Raging Goblin")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()

            game.castSpellTargetingPlayer(1, "Roar of the Crowd", 2).error shouldBe null
            game.resolveStack()

            val decision = game.getPendingDecision()
            decision.shouldBeInstanceOf<ChooseOptionDecision>()
            game.submitDecision(OptionChosenResponse(decision.id, decision.options.indexOf("Goblin")))

            withClue("two Goblins + a changeling + a kindred Goblin enchantment = 4") {
                game.getLifeTotal(2) shouldBe 16
                game.getLifeTotal(1) shouldBe 20
            }
        }

        test("deals damage to a creature, counting only the chosen type") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Roar of the Crowd")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardOnBattlefield(1, "Raging Goblin")
                .withCardOnBattlefield(1, "Raging Goblin")
                .withCardOnBattlefield(1, "Raging Goblin")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()

            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Roar of the Crowd", giant).error shouldBe null
            game.resolveStack()

            val decision = game.getPendingDecision()
            decision.shouldBeInstanceOf<ChooseOptionDecision>()
            game.submitDecision(OptionChosenResponse(decision.id, decision.options.indexOf("Goblin")))

            withClue("three Goblins deal 3 to the 3/3 Hill Giant") {
                game.isOnBattlefield("Hill Giant") shouldBe false
                game.isInGraveyard(2, "Hill Giant") shouldBe true
            }
            game.getLifeTotal(2) shouldBe 20
        }
    }
}

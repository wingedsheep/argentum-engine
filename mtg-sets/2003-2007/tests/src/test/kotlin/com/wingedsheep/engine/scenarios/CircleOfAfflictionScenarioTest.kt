package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Circle of Affliction — {1}{B} Enchantment: whenever a source of the chosen color deals damage to
 * you, you may pay {1}; if you do, target player loses 1 life and you gain 1 life.
 */
class CircleOfAfflictionScenarioTest : ScenarioTestBase() {
    init {
        /** Player 1 has cast the Circle naming red and has three lands left; player 2 has the burn. */
        fun board(): TestGame {
            val game = scenario().withPlayers("Player", "Opponent")
                .withCardInHand(1, "Circle of Affliction").withLandsOnBattlefield(1, "Swamp", 5)
                .withCardOnBattlefield(2, "Goblin Piker").withCardOnBattlefield(2, "Raging Goblin")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(2, "Lightning Bolt").withLandsOnBattlefield(2, "Mountain", 1)
                .withCardInLibrary(1, "Swamp").withCardInLibrary(2, "Mountain")
                .withActivePlayer(1).withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
            game.castSpell(1, "Circle of Affliction").error shouldBe null
            game.resolveStack()
            val decision = game.getPendingDecision().shouldBeInstanceOf<ChooseColorDecision>()
            game.submitDecision(ColorChosenResponse(decision.id, Color.RED)).error shouldBe null
            return game
        }

        /** Answers the target and payment prompts of every Circle trigger. */
        fun TestGame.resolveCircle(targetPlayer: Int, pay: Boolean): Int {
            var triggers = 0
            repeat(40) {
                when (val decision = getPendingDecision()) {
                    is ChooseTargetsDecision -> {
                        triggers++
                        selectTargets(listOf(if (targetPlayer == 1) player1Id else player2Id)).error shouldBe null
                    }
                    is YesNoDecision -> answerYesNo(pay).error shouldBe null
                    is SelectManaSourcesDecision ->
                        (if (pay) submitManaSourcesAutoPay() else submitManaSourcesDecision(autoPay = false)).error shouldBe null
                    null -> if (state.stack.isEmpty()) return triggers else resolveStack()
                    else -> error("unexpected decision $decision")
                }
            }
            error("the Circle's triggers never finished")
        }

        fun TestGame.bolt(targetPlayer: Int) {
            passPriority().error shouldBe null
            castSpellTargetingPlayer(2, "Lightning Bolt", targetPlayer).error shouldBe null
        }

        test("paying {1} once drains one life, however much damage was dealt") {
            val game = board()
            game.bolt(1)
            game.resolveCircle(targetPlayer = 2, pay = true) shouldBe 1
            game.getLifeTotal(1) shouldBe 20 - 3 + 1
            game.getLifeTotal(2) shouldBe 19
        }

        test("declining to pay does nothing") {
            val game = board()
            game.bolt(1)
            game.resolveCircle(targetPlayer = 2, pay = false) shouldBe 1
            game.getLifeTotal(1) shouldBe 17
            game.getLifeTotal(2) shouldBe 20
        }

        test("damage to another player doesn't trigger it") {
            val game = board()
            game.bolt(2)
            game.resolveStack()
            game.getPendingDecision().shouldBeNull()
            game.getLifeTotal(1) shouldBe 20
            game.getLifeTotal(2) shouldBe 17
        }

        test("two red attackers trigger it once each and a green one doesn't") {
            val game = board()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Goblin Piker" to 1, "Raging Goblin" to 1, "Grizzly Bears" to 1)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareNoBlockers().error shouldBe null
            repeat(6) { if (game.getLifeTotal(1) == 20) game.passPriority() }
            // 2 + 1 + 2 damage, then each trigger drains one.
            game.resolveCircle(targetPlayer = 2, pay = true) shouldBe 2
            game.getLifeTotal(1) shouldBe 20 - 5 + 2
            game.getLifeTotal(2) shouldBe 18
        }
    }
}

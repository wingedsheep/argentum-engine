package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Return to Dust — exile target artifact or enchantment; if you cast it during your main phase, you
 * may exile up to one other target artifact or enchantment.
 */
class ReturnToDustScenarioTest : ScenarioTestBase() {
    init {
        fun board(activePlayer: Int, phase: Phase, step: Step) = scenario()
            .withPlayers("Caster", "Opponent")
            .withActivePlayer(activePlayer)
            .inPhase(phase, step)
            .withCardInHand(1, "Return to Dust")
            .withLandsOnBattlefield(1, "Plains", 4)
            .withCardOnBattlefield(2, "Mox Pearl")
            .withCardOnBattlefield(2, "Glorious Anthem")

        fun TestGame.castAt(vararg names: String): ExecutionResult {
            val cardId = state.getHand(player1Id).first {
                state.getEntity(it)?.get<CardComponent>()?.name == "Return to Dust"
            }
            return execute(
                CastSpell(player1Id, cardId, names.map { ChosenTarget.Permanent(findPermanent(it)!!) })
            )
        }

        test("cast during your main phase, it exiles the first target and may exile the second") {
            for (accept in listOf(true, false)) {
                val game = board(1, Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN).build()
                game.castAt("Mox Pearl", "Glorious Anthem").error shouldBe null
                game.resolveStack()

                game.hasPendingDecision() shouldBe true
                game.answerYesNo(accept).error shouldBe null
                game.isInExile(2, "Mox Pearl") shouldBe true
                game.isInExile(2, "Glorious Anthem") shouldBe accept
                game.isOnBattlefield("Glorious Anthem") shouldBe !accept
            }
        }

        test("with only one target it asks nothing, and the two targets must differ") {
            val game = board(1, Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
            game.castAt("Mox Pearl", "Mox Pearl").error shouldNotBe null
            game.castAt("Mox Pearl").error shouldBe null
            game.resolveStack()

            game.hasPendingDecision() shouldBe false
            game.isInExile(2, "Mox Pearl") shouldBe true
            game.isOnBattlefield("Glorious Anthem") shouldBe true
        }

        test("cast outside your main phase, it can target two but exiles only the first") {
            val yourCombat = board(1, Phase.COMBAT, Step.BEGIN_COMBAT).build()
            val opponentsMain = board(2, Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN).build()
            opponentsMain.passPriority()

            for (game in listOf(yourCombat, opponentsMain)) {
                game.castAt("Mox Pearl", "Glorious Anthem").error shouldBe null
                game.resolveStack()

                game.hasPendingDecision() shouldBe false
                game.isInExile(2, "Mox Pearl") shouldBe true
                game.isOnBattlefield("Glorious Anthem") shouldBe true
            }
        }

        test("a copy exiles only the first target; the original, its first target gone, still exiles the second") {
            val game = board(1, Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardInHand(1, "Twincast")
                .withLandsOnBattlefield(1, "Island", 4)
                .build()
            game.castAt("Mox Pearl", "Glorious Anthem").error shouldBe null
            game.castSpellTargetingStackSpell(1, "Twincast", "Return to Dust").error shouldBe null
            game.resolveStack()
            game.skipTargets().error shouldBe null // the copy keeps both targets

            // The copy resolves without asking about the second target.
            game.passPriority().error shouldBe null
            game.passPriority().error shouldBe null
            game.hasPendingDecision() shouldBe false
            game.isInExile(2, "Mox Pearl") shouldBe true
            game.isOnBattlefield("Glorious Anthem") shouldBe true

            game.resolveStack()
            game.hasPendingDecision() shouldBe true
            game.answerYesNo(true).error shouldBe null
            game.isInExile(2, "Glorious Anthem") shouldBe true
        }
    }
}

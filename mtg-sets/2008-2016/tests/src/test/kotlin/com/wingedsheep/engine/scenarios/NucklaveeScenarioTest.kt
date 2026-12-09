package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Nucklavee (EVE #110) — {4}{U/R}{U/R} Creature — Beast 4/4.
 *
 *   When this creature enters, you may return target red sorcery card from your graveyard to your hand.
 *   When this creature enters, you may return target blue instant card from your graveyard to your hand.
 *
 * Pins that each trigger reaches only its own colour + card type: a red sorcery and a blue instant
 * come back, a red instant and a blue sorcery stay in the graveyard.
 */
class NucklaveeScenarioTest : ScenarioTestBase() {

    init {
        test("returns the red sorcery and the blue instant, never the red instant or blue sorcery") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardInHand(1, "Nucklavee")
                .withLandsOnBattlefield(1, "Island", 6)
                .withCardInGraveyard(1, "Lava Axe") // red sorcery
                .withCardInGraveyard(1, "Counterspell") // blue instant
                .withCardInGraveyard(1, "Lightning Bolt") // red instant
                .withCardInGraveyard(1, "Divination") // blue sorcery
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bolt = game.findCardsInGraveyard(1, "Lightning Bolt").single()
            val divination = game.findCardsInGraveyard(1, "Divination").single()

            game.castSpell(1, "Nucklavee").error shouldBe null
            game.resolveStack()

            repeat(20) {
                when (val d = game.getPendingDecision()) {
                    is OrderTriggersDecision ->
                        game.submitDecision(TriggerOrderResponse(d.id, d.triggers.indices.toList()))
                    is ChooseTargetsDecision -> {
                        val legal = d.legalTargets[0].orEmpty()
                        withClue("neither trigger may target the red instant or the blue sorcery") {
                            legal shouldNotContain bolt
                            legal shouldNotContain divination
                        }
                        game.submitDecision(TargetsResponse(d.id, mapOf(0 to listOf(legal.first()))))
                    }
                    is YesNoDecision -> game.submitDecision(YesNoResponse(d.id, true))
                    null -> if (game.state.stack.isNotEmpty()) game.resolveStack()
                    else -> error("unexpected decision $d")
                }
            }

            game.isOnBattlefield("Nucklavee") shouldBe true
            withClue("the red sorcery and blue instant are back in hand") {
                game.isInHand(1, "Lava Axe") shouldBe true
                game.isInHand(1, "Counterspell") shouldBe true
            }
            withClue("the off-colour / off-type cards stay in the graveyard") {
                game.isInGraveyard(1, "Lightning Bolt") shouldBe true
                game.isInGraveyard(1, "Divination") shouldBe true
            }
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.AlternativePaymentChoice
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Tombstalker — Six exiled cards pay its whole generic cost; {B}{B} still needs mana. */
class TombstalkerScenarioTest : ScenarioTestBase() {

    private fun board(swamps: Int) = scenario().withPlayers()
        .withCardInHand(1, "Tombstalker")
        .withLandsOnBattlefield(1, "Swamp", swamps)
        .apply { repeat(6) { withCardInGraveyard(1, "Forest") } }
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.castWithDelve() = execute(
        CastSpell(
            player1Id, findCardsInHand(1, "Tombstalker").single(),
            alternativePayment = AlternativePaymentChoice(delvedCards = state.getGraveyard(player1Id))
        )
    )

    init {
        test("delving six cards casts a 5/5 flier for two Swamps") {
            val game = board(swamps = 2)
            game.castWithDelve().error shouldBe null
            game.graveyardSize(1) shouldBe 0
            game.resolveStack()
            val demon = game.findPermanent("Tombstalker")!!
            game.state.projectedState.getPower(demon) shouldBe 5
            game.state.projectedState.hasKeyword(demon, Keyword.FLYING) shouldBe true
        }

        test("delve can't pay the black mana") {
            val game = board(swamps = 1)
            game.castWithDelve().error shouldNotBe null
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/** Yawning Fissure (M10) — each opponent sacrifices a land of their choice. */
class YawningFissureScenarioTest : ScenarioTestBase() {
    init {
        test("the opponent sacrifices one land of their choice; the caster keeps theirs") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Yawning Fissure")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withLandsOnBattlefield(2, "Forest", 1)
                .withLandsOnBattlefield(2, "Island", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Yawning Fissure").error shouldBe null
            game.resolveStack()
            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            decision.playerId shouldBe game.player2Id
            game.selectCards(listOf(game.findPermanent("Island")!!)).error shouldBe null
            game.resolveStack()

            game.findPermanent("Island") shouldBe null
            game.isInGraveyard(2, "Island") shouldBe true
            game.findPermanent("Forest") shouldNotBe null
            game.findPermanents("Mountain").size shouldBe 5
        }
    }
}

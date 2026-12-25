package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.cns.cards.MuzzioVisionaryArchitect
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class MuzzioVisionaryArchitectScenarioTest : ScenarioTestBase() {
    init {
        test("the highest artifact mana value limits the number inspected") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Muzzio, Visionary Architect")
                .withCardOnBattlefield(1, "Mind Stone")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardInLibrary(1, "Sol Ring")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Gilded Lotus")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Muzzio, Visionary Architect")!!
            val ring = game.findCardsInLibrary(1, "Sol Ring").single()
            val lotus = game.findCardsInLibrary(1, "Gilded Lotus").single()
            game.execute(ActivateAbility(game.player1Id, source, MuzzioVisionaryArchitect.activatedAbilities.single().id)).error shouldBe null
            game.resolveStack()
            val decision = game.state.pendingDecision as SelectCardsDecision
            (lotus in decision.options) shouldBe false
            game.selectCards(listOf(ring)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Sol Ring") shouldBe true
            game.state.getLibrary(game.player1Id).first() shouldBe lotus
        }
    }
}

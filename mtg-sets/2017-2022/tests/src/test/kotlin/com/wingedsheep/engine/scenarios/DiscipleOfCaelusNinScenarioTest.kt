package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class DiscipleOfCaelusNinScenarioTest : ScenarioTestBase() {
    init {
        test("each player can leave permanents unchosen and the Disciple stays") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Disciple of Caelus Nin")
                .withLandsOnBattlefield(1, "Plains", 5)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Disciple of Caelus Nin").error shouldBe null
            game.resolveStack()
            game.skipSelection().error shouldBe null
            game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Disciple of Caelus Nin") shouldBe true
            game.state.getEntity(bears)!!.has<PhasedOutComponent>() shouldBe false
            game.state.getEntity(giant)!!.has<PhasedOutComponent>() shouldBe true
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.state.getEntity(giant)!!.has<PhasedOutComponent>() shouldBe true
        }
    }
}

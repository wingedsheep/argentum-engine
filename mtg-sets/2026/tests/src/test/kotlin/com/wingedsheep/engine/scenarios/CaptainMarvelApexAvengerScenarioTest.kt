package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class CaptainMarvelApexAvengerScenarioTest : ScenarioTestBase() {

    init {
        test("a single placement of three counters can be copied in full") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Captain Marvel, Apex Avenger")
                .withCardOnBattlefield(1, "Gamma Grotesque")
                .withLandsOnBattlefield(1, "Forest", 6)
                .apply { repeat(5) { withCardInLibrary(1, "Forest") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Gamma Grotesque")!!
            val ability = cardRegistry.getCard("Gamma Grotesque")!!.script.activatedAbilities.single()
            val activate = ActivateAbility(game.player1Id, source, ability.id)
            game.execute(activate).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()
            val marvel = game.findPermanent("Captain Marvel, Apex Avenger")!!
            game.answerYesNo(true).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(marvel) shouldBe 7
            game.state.projectedState.getPower(source) shouldBe 6
            game.handSize(1) shouldBe 1
        }
    }
}

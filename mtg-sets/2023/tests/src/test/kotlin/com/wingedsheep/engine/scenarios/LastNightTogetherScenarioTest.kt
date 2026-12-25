package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LastNightTogetherScenarioTest : ScenarioTestBase() {
    init {
        test("only the two chosen creatures can attack during the added combat") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Last Night Together")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant", tapped = true)
                .withCardOnBattlefield(1, "Craw Wurm")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bear = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Last Night Together").single(),
                listOf(ChosenTarget.Permanent(bear), ChosenTarget.Permanent(giant))
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bear) shouldBe 4
            game.state.projectedState.hasKeyword(bear, Keyword.INDESTRUCTIBLE) shouldBe true
            game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe false
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            (game.declareAttackers(mapOf("Craw Wurm" to 2)).error != null) shouldBe true
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe false
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Craw Wurm" to 2)).error shouldBe null
        }
    }
}

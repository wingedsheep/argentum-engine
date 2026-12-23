package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class PhantasmalMountScenarioTest : ScenarioTestBase() {
    init {
        for (bounce in listOf("Phantasmal Mount", "Grizzly Bears")) {
            test("returning $bounce sacrifices the other half of the pair") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Phantasmal Mount")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardInHand(1, "Unsummon")
                    .withLandsOnBattlefield(1, "Island", 1)
                    .build()
                val bears = game.findPermanent("Grizzly Bears")!!
                game.execute(ActivateAbility(
                    game.player1Id, game.findPermanent("Phantasmal Mount")!!,
                    cardRegistry.getCard("Phantasmal Mount")!!.script.activatedAbilities.single().id,
                    targets = listOf(ChosenTarget.Permanent(bears))
                )).error shouldBe null
                game.resolveStack()
                game.state.projectedState.getPower(bears) shouldBe 3
                game.state.projectedState.hasKeyword(bears, Keyword.FLYING) shouldBe true
                game.castSpell(1, "Unsummon", game.findPermanent(bounce)!!).error shouldBe null
                game.resolveStack()
                game.isInHand(1, bounce) shouldBe true
                val other = if (bounce == "Grizzly Bears") "Phantasmal Mount" else "Grizzly Bears"
                game.isInGraveyard(1, other) shouldBe true
            }
        }
    }
}

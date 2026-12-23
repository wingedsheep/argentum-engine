package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class KjeldoranPrideScenarioTest : ScenarioTestBase() {
    init {
        for (destroyed in listOf(false, true)) {
            test("the move ability ${if (destroyed) "does nothing once the Aura is gone" else "moves the Aura"}") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardOnBattlefield(1, "Hill Giant")
                    .withCardInHand(1, "Kjeldoran Pride")
                    .withCardInHand(1, "Disenchant")
                    .withLandsOnBattlefield(1, "Plains", 4)
                    .withLandsOnBattlefield(1, "Island", 3)
                    .build()
                val giant = game.findPermanent("Hill Giant")!!
                game.castSpell(1, "Kjeldoran Pride", game.findPermanent("Grizzly Bears")!!).error shouldBe null
                game.resolveStack()
                val pride = game.findPermanent("Kjeldoran Pride")!!
                game.execute(ActivateAbility(
                    game.player1Id, pride,
                    cardRegistry.requireCard("Kjeldoran Pride").script.activatedAbilities.single().id,
                    listOf(ChosenTarget.Permanent(giant)),
                )).error shouldBe null
                if (destroyed) game.castSpell(1, "Disenchant", pride).error shouldBe null
                game.resolveStack()
                val attached = game.state.getEntity(giant)!!.get<AttachmentsComponent>()?.attachedIds.orEmpty()
                (pride in attached) shouldBe !destroyed
            }
        }
    }
}

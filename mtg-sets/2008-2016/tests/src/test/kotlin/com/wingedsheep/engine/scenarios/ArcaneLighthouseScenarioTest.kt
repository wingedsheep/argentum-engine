package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class ArcaneLighthouseScenarioTest : ScenarioTestBase() {
    init {
        test("opposing creatures lose hexproof from a color too, and can't regain it") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Arcane Lighthouse")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .withCardInHand(1, "Murder")
                .withCardOnBattlefield(2, "Knight of Grace")
                .build()
            val knight = game.findPermanent("Knight of Grace")!!
            game.castSpell(1, "Murder", knight).error shouldNotBe null
            val lighthouse = game.findPermanent("Arcane Lighthouse")!!
            game.execute(ActivateAbility(
                game.player1Id, lighthouse, cardRegistry.getCard("Arcane Lighthouse")!!.activatedAbilities[1].id,
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getKeywords(knight).none { it.startsWith("HEXPROOF") } shouldBe true
            game.castSpell(1, "Murder", knight).error shouldBe null
        }
    }
}

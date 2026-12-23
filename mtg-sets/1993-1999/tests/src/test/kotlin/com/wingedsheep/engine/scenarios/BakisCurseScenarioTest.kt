package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class BakisCurseScenarioTest : ScenarioTestBase() {
    init {
        test("each creature counts its own Auras and ignores Equipment") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Centaur Courser")
                .withCardAttachedTo(2, "Flight", "Centaur Courser")
                .withCardAttachedTo(1, "Short Sword", "Centaur Courser")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardAttachedTo(1, "Unholy Strength", "Hill Giant")
                .withCardAttachedTo(2, "Fear", "Hill Giant")
                .withCardInHand(1, "Baki's Curse")
                .withLandsOnBattlefield(1, "Island", 4)
                .build()
            val courser = game.findPermanent("Centaur Courser")!!
            game.castSpell(1, "Baki's Curse").error shouldBe null
            game.resolveStack()
            game.state.getEntity(courser)!!.get<DamageComponent>()!!.amount shouldBe 2
            game.isInGraveyard(2, "Hill Giant") shouldBe true
        }
    }
}

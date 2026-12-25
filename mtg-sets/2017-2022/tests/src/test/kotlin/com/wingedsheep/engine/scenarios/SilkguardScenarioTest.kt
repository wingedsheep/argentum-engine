package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.nec.cards.Silkguard
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.shouldBe

class SilkguardScenarioTest : ScenarioTestBase() {

    init {
        test("newly modified targets and existing modifications gain hexproof") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Silkguard")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Centaur Courser")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardAttachedTo(1, "Holy Strength", "Centaur Courser")
                .withCardAttachedTo(2, "Unholy Strength", "Hill Giant")
                .withCardOnBattlefield(1, "Short Sword")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castXSpell(1, "Silkguard", 1, bears).error shouldBe null
            game.resolveStack()

            val projected = game.state.projectedState
            projected.getPower(bears) shouldBe 3
            fun protectedBySpell(name: String) = projected.hasKeyword(game.findPermanent(name)!!, Keyword.HEXPROOF)
            protectedBySpell("Grizzly Bears") shouldBe true
            protectedBySpell("Centaur Courser") shouldBe true
            protectedBySpell("Holy Strength") shouldBe true
            protectedBySpell("Short Sword") shouldBe true
            protectedBySpell("Hill Giant") shouldBe false
            protectedBySpell("Unholy Strength") shouldBe false
        }
    }
}

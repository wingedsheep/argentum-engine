package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class KatabaticWindsScenarioTest : ScenarioTestBase() {
    init {
        test("forbids the tap symbol on flyers including mana abilities but leaves other costs available") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Katabatic Winds")
                .withCardOnBattlefield(1, "Birds of Paradise")
                .withCardOnBattlefield(1, "Llanowar Elves")
                .withCardOnBattlefield(1, "Rainbow Efreet")
                .withLandsOnBattlefield(1, "Island", 2)
                .build()
            val sources = LegalActionEnumerator.create(cardRegistry).enumerate(game.state, game.player1Id)
                .mapNotNull { (it.action as? ActivateAbility)?.sourceId }
            (game.findPermanent("Birds of Paradise")!! in sources) shouldBe false
            (game.findPermanent("Llanowar Elves")!! in sources) shouldBe true
            (game.findPermanent("Rainbow Efreet")!! in sources) shouldBe true
        }
    }
}

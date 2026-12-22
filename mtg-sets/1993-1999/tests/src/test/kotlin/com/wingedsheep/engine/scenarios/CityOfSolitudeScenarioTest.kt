package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class CityOfSolitudeScenarioTest : ScenarioTestBase() {
    init {
        for (active in listOf(1, 2)) {
            test("only player $active can activate land mana abilities on their own turn") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "City of Solitude")
                    .withLandsOnBattlefield(1, "Island", 1)
                    .withLandsOnBattlefield(2, "Mountain", 1)
                    .withActivePlayer(active)
                    .build()
                val actions = LegalActionEnumerator.create(cardRegistry)
                val island = game.findPermanent("Island")!!
                val mountain = game.findPermanent("Mountain")!!
                actions.enumerate(game.state, game.player1Id).any {
                    (it.action as? ActivateAbility)?.sourceId == island
                } shouldBe (active == 1)
                actions.enumerate(game.state, game.player2Id).any {
                    (it.action as? ActivateAbility)?.sourceId == mountain
                } shouldBe (active == 2)
            }
        }
    }
}

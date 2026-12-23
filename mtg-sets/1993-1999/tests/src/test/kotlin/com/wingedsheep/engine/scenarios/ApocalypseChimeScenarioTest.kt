package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ApocalypseChimeScenarioTest : ScenarioTestBase() {
    init {
        test("original set follows the name and excludes tokens") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Apocalypse Chime")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withCardOnBattlefield(1, "Aysen Abbey")
                .withCardOnBattlefield(2, "Anaba Bodyguard")
                .withCardOnBattlefield(2, "Anaba Shaman", isToken = true)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            val chime = game.findPermanent("Apocalypse Chime")!!
            game.execute(ActivateAbility(
                game.player1Id, chime, cardRegistry.getCard("Apocalypse Chime")!!.activatedAbilities.single().id
            )).error shouldBe null
            game.isInGraveyard(1, "Apocalypse Chime") shouldBe true
            game.resolveStack()
            game.isInGraveyard(1, "Aysen Abbey") shouldBe true
            game.isInGraveyard(2, "Anaba Bodyguard") shouldBe true
            game.isOnBattlefield("Anaba Shaman") shouldBe true
            game.isOnBattlefield("Grizzly Bears") shouldBe true
        }
    }
}

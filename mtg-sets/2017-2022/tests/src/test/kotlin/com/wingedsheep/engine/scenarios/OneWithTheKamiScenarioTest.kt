package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class OneWithTheKamiScenarioTest : ScenarioTestBase() {

    init {
        test("only the host and modified creatures you control contribute their final power") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Centaur Courser")
                .withCardOnBattlefield(1, "Walking Corpse")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withCardAttachedTo(1, "One with the Kami", "Grizzly Bears")
                .withCardAttachedTo(1, "Holy Strength", "Centaur Courser")
                .withCardAttachedTo(2, "Unholy Strength", "Llanowar Elves")
                .withCardsInHand(1, "Murder", 4)
                .withLandsOnBattlefield(1, "Swamp", 12)
                .build()
            fun kill(name: String) {
                game.castSpell(1, "Murder", game.findPermanent(name)!!).error shouldBe null
                game.resolveStack()
            }
            kill("Walking Corpse")
            kill("Llanowar Elves")
            game.findPermanents("Spirit Token").size shouldBe 0
            kill("Centaur Courser")
            game.findPermanents("Spirit Token").size shouldBe 4
            kill("Grizzly Bears")
            game.findPermanents("Spirit Token").size shouldBe 6
        }
    }
}

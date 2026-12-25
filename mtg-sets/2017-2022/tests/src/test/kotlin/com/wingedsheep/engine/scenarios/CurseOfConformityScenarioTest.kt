package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class CurseOfConformityScenarioTest : ScenarioTestBase() {
    init {
        test("only the enchanted player’s nonlegendary creatures lose their types") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Llanowar Elves")
                .withCardOnBattlefield(2, "Isamaru, Hound of Konda")
                .withCardInHand(1, "Curse of Conformity")
                .withLandsOnBattlefield(1, "Plains", 6)
                .build()
            game.castSpellTargetingPlayer(1, "Curse of Conformity", 2).error shouldBe null
            game.resolveStack()
            val elves = game.findPermanent("Llanowar Elves")!!
            val projected = game.state.projectedState
            projected.getPower(elves) shouldBe 3
            projected.getToughness(elves) shouldBe 3
            projected.hasSubtype(elves, "Elf") shouldBe false
            projected.hasSubtype(elves, "Druid") shouldBe false
            projected.hasSubtype(game.findPermanent("Grizzly Bears")!!, "Bear") shouldBe true
            projected.getPower(game.findPermanent("Isamaru, Hound of Konda")!!) shouldBe 2
        }
    }
}

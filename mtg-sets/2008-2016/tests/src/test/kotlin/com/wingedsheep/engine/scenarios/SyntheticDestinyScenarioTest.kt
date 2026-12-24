package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class SyntheticDestinyScenarioTest : ScenarioTestBase() {
    init {
        test("the delayed reveal counts exiled creatures and stops after enough matches") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardInHand(1, "Synthetic Destiny")
                .withLandsOnBattlefield(1, "Island", 6)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(1, "Llanowar Elves")
                .build()
            game.castSpell(1, "Synthetic Destiny").error shouldBe null
            game.resolveStack()

            game.isOnBattlefield("Grizzly Bears") shouldBe false
            game.isOnBattlefield("Hill Giant") shouldBe false
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            game.isOnBattlefield("Hill Giant") shouldBe true
            game.isOnBattlefield("Llanowar Elves") shouldBe true
            game.findCardsInLibrary(1, "Forest").size shouldBe 1
            game.isOnBattlefield("Ornithopter") shouldBe false
        }

        test("an exiled token still counts, though it is gone by the end step") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Ornithopter", isToken = true)
                .withCardInHand(1, "Synthetic Destiny")
                .withLandsOnBattlefield(1, "Island", 6)
                .withCardInLibrary(1, "Hill Giant")
                .withCardInLibrary(1, "Llanowar Elves")
                .withCardInLibrary(1, "Serra Angel")
                .build()
            game.castSpell(1, "Synthetic Destiny").error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.ENDING, Step.END)
            game.resolveStack()
            listOf("Hill Giant", "Llanowar Elves", "Serra Angel").count { game.isOnBattlefield(it) } shouldBe 2
        }
    }
}

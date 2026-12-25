package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PrimevalSpawnScenarioTest : ScenarioTestBase() {

    init {
        test("putting the card directly onto the battlefield exiles it instead") {
            val game = scenario().withPlayers()
                .withCardInGraveyard(1, "Primeval Spawn")
                .withCardInHand(1, "Reanimate")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpellTargetingGraveyardCard(1, "Reanimate", 1, "Primeval Spawn").error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Primeval Spawn") shouldBe true
            game.isOnBattlefield("Primeval Spawn") shouldBe false
            game.state.stack.size shouldBe 0
        }

        test("paying the mana cost allows it to enter") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Primeval Spawn")
                .withLandsOnBattlefield(1, "Plains", 6)
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Forest", 1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Primeval Spawn").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Primeval Spawn") shouldBe true
            game.isInExile(1, "Primeval Spawn") shouldBe false
        }
    }
}

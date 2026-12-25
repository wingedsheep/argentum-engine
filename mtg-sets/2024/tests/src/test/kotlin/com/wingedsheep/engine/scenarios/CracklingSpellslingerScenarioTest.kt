package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.effects.StormCopyEffect
import io.kotest.matchers.shouldBe

class CracklingSpellslingerScenarioTest : ScenarioTestBase() {
    init {
        test("Only the next qualifying spell gets storm and counts the Spellslinger itself") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Crackling Spellslinger")
                .withLandsOnBattlefield(1, "Mountain", 7)
                .withCardInHand(1, "Lightning Bolt")
                .withCardInHand(1, "Shock")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Crackling Spellslinger").error shouldBe null
            game.resolveStack()

            game.castSpellTargetingPlayer(1, "Lightning Bolt", 2).error shouldBe null
            val copies = game.state.stack.mapNotNull {
                game.state.getEntity(it)?.get<TriggeredAbilityOnStackComponent>()?.effect as? StormCopyEffect
            }
            copies.single().copyCount shouldBe 1
            game.state.pendingNextSpellKeywords.size shouldBe 0
        }
    }
}

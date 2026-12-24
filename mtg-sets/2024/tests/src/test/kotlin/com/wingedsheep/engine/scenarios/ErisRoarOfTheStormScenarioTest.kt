package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ErisRoarOfTheStormScenarioTest : ScenarioTestBase() {
    init {
        test("Cost reduction counts distinct mana values among instants and sorceries only") {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardInHand(1, "Eris, Roar of the Storm")
                .withCardInGraveyard(1, "Lightning Bolt")
                .withCardInGraveyard(1, "Giant Growth")
                .withCardInGraveyard(1, "Divination")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Island", 5)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val eris = game.findCardsInHand(1, "Eris, Roar of the Storm").single()
            val action = game.getLegalActions(1).first { (it.action as? CastSpell)?.cardId == eris }
            action.manaCostString shouldBe "{4}{U}{R}"
            action.isAffordable shouldBe true
        }
    }
}

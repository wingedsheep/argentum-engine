package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

class SongOfBloodScenarioTest : ScenarioTestBase() {
    init {
        test("the bonus remembers the milled creatures even if one leaves the graveyard before combat") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Song of Blood")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(1, "Llanowar Elves")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Serra Angel")
                .build()
            game.castSpell(1, "Song of Blood").error shouldBe null
            game.resolveStack()
            val angel = game.findCardsInGraveyard(1, "Serra Angel").single()
            game.state = game.zones.moveToZone(game.state, angel, Zone.EXILE).state

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bears) shouldBe 4
            game.state.projectedState.getToughness(bears) shouldBe 2
            game.state.projectedState.getPower(game.findPermanent("Hill Giant")!!) shouldBe 3
        }

        test("a replacement that exiles the milled creatures leaves the attacker without a bonus") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Song of Blood")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Rest in Peace")
                .withCardInLibrary(1, "Llanowar Elves")
                .withCardInLibrary(1, "Serra Angel")
                .build()
            game.castSpell(1, "Song of Blood").error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Llanowar Elves") shouldBe true
            game.isInExile(1, "Serra Angel") shouldBe true

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Grizzly Bears")!!) shouldBe 2
        }
    }
}

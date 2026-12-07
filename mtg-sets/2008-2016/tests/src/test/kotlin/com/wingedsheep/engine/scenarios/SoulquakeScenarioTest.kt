package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Soulquake (ARB #30) — "Return all creatures on the battlefield and all creature cards in
 * graveyards to their owners' hands." One gather across battlefield and graveyard for every
 * player: each player's creatures and creature cards land in their own hand, while lands,
 * noncreature graveyard cards and Soulquake itself stay put.
 */
class SoulquakeScenarioTest : ScenarioTestBase() {
    init {
        test("returns every creature and every graveyard creature card to its owner's hand") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Soulquake")
                .withLandsOnBattlefield(1, "Island", 2)
                .withLandsOnBattlefield(1, "Swamp", 5)
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInGraveyard(1, "Llanowar Elves")
                .withCardInGraveyard(1, "Lightning Bolt")
                .withCardInGraveyard(2, "Raging Goblin")
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Soulquake").error shouldBe null
            game.resolveStack()

            withClue("creatures on the battlefield return to their owners' hands") {
                game.isInHand(1, "Hill Giant") shouldBe true
                game.isInHand(2, "Grizzly Bears") shouldBe true
                game.findPermanent("Hill Giant") shouldBe null
                game.findPermanent("Grizzly Bears") shouldBe null
            }
            withClue("creature cards in graveyards return to their owners' hands") {
                game.isInHand(1, "Llanowar Elves") shouldBe true
                game.isInHand(2, "Raging Goblin") shouldBe true
            }
            withClue("noncreature cards and lands are untouched") {
                game.isInGraveyard(1, "Lightning Bolt") shouldBe true
                game.isInGraveyard(1, "Soulquake") shouldBe true
                game.findPermanents("Island").size shouldBe 2
            }
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Umbra Stalker (EVE #48) — {4}{B}{B}{B} Creature — Elemental, star/star.
 *
 *   Chroma — Umbra Stalker's power and toughness are each equal to the number of black mana
 *   symbols in the mana costs of cards in your graveyard.
 */
class UmbraStalkerScenarioTest : ScenarioTestBase() {

    init {
        test("counts black pips in your graveyard, hybrid included, and ignores the opponent's") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Umbra Stalker")
                .withCardInGraveyard(1, "Gravedigger")      // {3}{B}: 1
                .withCardInGraveyard(1, "Dark Ritual")      // {B}: 1
                .withCardInGraveyard(1, "Creakwood Liege")  // {1}{B/G}{B/G}{B/G}: 3
                .withCardInGraveyard(1, "Lightning Bolt")   // {R}: 0
                .withCardInGraveyard(2, "Dark Ritual")      // not yours
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val stalker = game.findPermanent("Umbra Stalker")!!
            game.state.projectedState.getPower(stalker) shouldBe 5
            game.state.projectedState.getToughness(stalker) shouldBe 5
        }

        test("with no black pips in your graveyard it is 0/0 and dies on resolution") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Umbra Stalker")
                .withLandsOnBattlefield(1, "Swamp", 7)
                .withCardInGraveyard(1, "Lightning Bolt")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val cast = game.castSpell(1, "Umbra Stalker")
            withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
            game.resolveStack()

            game.isOnBattlefield("Umbra Stalker") shouldBe false
            game.isInGraveyard(1, "Umbra Stalker") shouldBe true
        }
    }
}

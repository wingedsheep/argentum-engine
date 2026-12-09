package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.OdiousTrow
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Odious Trow (EVE #125) — {B/G} Creature — Troll 1/1.
 *
 *   {1}{B/G}: Regenerate this creature.
 */
class OdiousTrowScenarioTest : ScenarioTestBase() {

    private val regenId = OdiousTrow.activatedAbilities.first().id

    init {
        test("a regeneration shield saves it from lethal damage, tapping it") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Odious Trow")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val trow = game.findPermanent("Odious Trow")!!

            // Bolt first (only the Mountain makes {R}), then the shield on top resolves first.
            game.castSpell(1, "Lightning Bolt", trow).error shouldBe null
            game.execute(
                ActivateAbility(playerId = game.player1Id, sourceId = trow, abilityId = regenId)
            ).error shouldBe null
            game.resolveStack()

            withClue("the shield replaces destruction: the Trow stays, tapped") {
                game.isOnBattlefield("Odious Trow") shouldBe true
                game.state.getEntity(trow)?.has<TappedComponent>() shouldBe true
            }
        }

        test("without a shield it dies to the same bolt") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Odious Trow")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Lightning Bolt", game.findPermanent("Odious Trow")!!).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Odious Trow") shouldBe true
        }
    }
}

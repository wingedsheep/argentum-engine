package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.CreakwoodGhoul
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe

/**
 * Creakwood Ghoul (EVE #34) — {4}{B} Creature — Plant Zombie 3/3.
 *
 *   {B/G}{B/G}: Exile target card from a graveyard. You gain 1 life.
 */
class CreakwoodGhoulScenarioTest : ScenarioTestBase() {

    private val abilityId = CreakwoodGhoul.activatedAbilities.first().id

    init {
        test("exiles a card from an opponent's graveyard and gains 1 life") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Creakwood Ghoul")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardInGraveyard(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findCardsInGraveyard(2, "Grizzly Bears").single()
            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Creakwood Ghoul")!!,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Card(bears, game.player2Id, Zone.GRAVEYARD)),
                )
            ).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Grizzly Bears") shouldBe false
            game.isInExile(2, "Grizzly Bears") shouldBe true
            game.getLifeTotal(1) shouldBe 21
        }
    }
}

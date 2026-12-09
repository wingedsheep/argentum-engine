package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Mistveil Plains (SHM #275) — Land — Plains. "This land enters tapped. {W}, {T}: Put target card
 * from your graveyard on the bottom of your library. Activate only if you control two or more white
 * permanents."
 */
class MistveilPlainsScenarioTest : ScenarioTestBase() {
    init {
        val abilityId = cardRegistry.getCard("Mistveil Plains")!!.activatedAbilities.first().id

        test("with two white permanents, puts a graveyard card on the bottom of its owner's library") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Mistveil Plains")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInLibrary(1, "Forest")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val plains = game.findPermanent("Mistveil Plains")!!
            val bears = game.findCardsInGraveyard(1, "Grizzly Bears").single()
            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = plains,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Card(bears, game.player1Id, Zone.GRAVEYARD)),
                )
            ).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.isInGraveyard(1, "Grizzly Bears") shouldBe false
            game.state.getLibrary(game.player1Id).last() shouldBe bears
        }

        test("with only one white permanent the ability can't be activated") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Mistveil Plains")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val plains = game.findPermanent("Mistveil Plains")!!
            val bears = game.findCardsInGraveyard(1, "Grizzly Bears").single()
            withClue("lands are colourless, so the Plains don't count as white permanents") {
                game.execute(
                    ActivateAbility(
                        playerId = game.player1Id,
                        sourceId = plains,
                        abilityId = abilityId,
                        targets = listOf(ChosenTarget.Card(bears, game.player1Id, Zone.GRAVEYARD)),
                    )
                ).error shouldNotBe null
            }
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }

        test("it can't target a card in an opponent's graveyard") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Mistveil Plains")
                .withLandsOnBattlefield(1, "Plains", 1)
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardOnBattlefield(1, "Savannah Lions")
                .withCardInGraveyard(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val plains = game.findPermanent("Mistveil Plains")!!
            val bears = game.findCardsInGraveyard(2, "Grizzly Bears").single()
            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = plains,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Card(bears, game.player2Id, Zone.GRAVEYARD)),
                )
            ).error shouldNotBe null
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
        }
    }
}

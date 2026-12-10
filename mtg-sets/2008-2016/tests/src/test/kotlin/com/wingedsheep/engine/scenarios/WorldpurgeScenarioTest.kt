package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Worldpurge (SHM #156) — "Return all permanents to their owners' hands. Each player chooses up
 * to seven cards in their hand, then shuffles the rest into their library. Each player loses all
 * unspent mana."
 *
 * Proves every permanent (lands included, both sides) goes to its owner's hand, that each player
 * in APNAP order chooses up to seven cards from their own hand — even a player holding seven or
 * fewer is asked, since "up to" lets them keep fewer — that the unchosen cards go into their own
 * library, and that both players' floating mana is lost.
 */
class WorldpurgeScenarioTest : ScenarioTestBase() {

    init {
        context("Worldpurge") {

            test("bounces everything, each player keeps up to seven, the rest is shuffled away, pools empty") {
                val game = scenario()
                    .withPlayers()
                    .withLandsOnBattlefield(1, "Island", 8)
                    .withCardInHand(1, "Worldpurge")
                    .withCardInHand(1, "Grizzly Bears")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withLandsOnBattlefield(2, "Forest", 1)
                    .withCardsInHand(2, "Forest", 2)
                    .withCardInLibrary(1, "Plains")
                    .withCardInLibrary(2, "Plains")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val cast = game.castSpell(1, "Worldpurge")
                withClue("cast: ${cast.error}") { cast.error shouldBe null }
                game.state = game.state.updateEntity(game.player1Id) { it.with(ManaPoolComponent(colorless = 2)) }
                game.state = game.state.updateEntity(game.player2Id) { it.with(ManaPoolComponent(colorless = 3)) }
                val p1Library = game.librarySize(1)
                val p2Library = game.librarySize(2)
                game.resolveStack()

                withClue("every permanent left the battlefield") {
                    game.state.getBattlefield() shouldBe emptyList()
                }

                // Player 1 (active) chooses first: 8 bounced Islands + Grizzly Bears = 9 cards.
                val first = game.getPendingDecision()
                first.shouldBeInstanceOf<SelectCardsDecision>()
                first.playerId shouldBe game.player1Id
                first.minSelections shouldBe 0
                first.maxSelections shouldBe 7
                first.options.size shouldBe 9
                val p1Keep = first.options.take(7)
                game.selectCards(p1Keep)

                // Player 2 holds four cards (bounced Bears + Forest, two Forests) and is still asked.
                val second = game.getPendingDecision()
                second.shouldBeInstanceOf<SelectCardsDecision>()
                second.playerId shouldBe game.player2Id
                second.minSelections shouldBe 0
                second.options.size shouldBe 4
                val p2Keep = second.options.take(1)
                game.selectCards(p2Keep)

                game.hasPendingDecision() shouldBe false
                game.state.getHand(game.player1Id) shouldContainExactlyInAnyOrder p1Keep
                game.state.getHand(game.player2Id) shouldContainExactlyInAnyOrder p2Keep
                withClue("the unchosen cards went into their owners' libraries") {
                    game.librarySize(1) shouldBe p1Library + 2
                    game.librarySize(2) shouldBe p2Library + 3
                }
                game.isInGraveyard(1, "Worldpurge") shouldBe true
                withClue("each player lost all unspent mana") {
                    game.state.getEntity(game.player1Id)!!.get<ManaPoolComponent>()!!.total shouldBe 0
                    game.state.getEntity(game.player2Id)!!.get<ManaPoolComponent>()!!.total shouldBe 0
                }
            }
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Scenario test for Put Away (SHM #48) — {2}{U}{U} Instant.
 *
 *   Counter target spell. You may shuffle up to one target card from your graveyard into your library.
 *
 * Pins the two-target binding (the counter hits the spell, the shuffle hits the graveyard card),
 * the resolution-time "you may", and the no-card cast that asks nothing.
 */
class PutAwayScenarioTest : ScenarioTestBase() {

    private fun setUp() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardInHand(1, "Put Away")
        .withLandsOnBattlefield(1, "Island", 4)
        .withCardInGraveyard(1, "Grizzly Bears")
        .withCardInGraveyard(1, "Divination")
        .withCardInLibrary(1, "Plains")
        .withCardInHand(2, "Hill Giant")
        .withLandsOnBattlefield(2, "Mountain", 4)
        .withActivePlayer(2)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        context("Put Away") {

            test("counters the spell and shuffles the targeted graveyard card into the library") {
                val game = setUp()
                game.castSpell(2, "Hill Giant").error shouldBe null
                game.passPriority()

                val giant = game.state.stack.first {
                    game.state.getEntity(it)?.get<CardComponent>()?.name == "Hill Giant"
                }
                val putAway = game.findCardsInHand(1, "Put Away").single()
                val bears = game.findCardsInGraveyard(1, "Grizzly Bears").single()

                val cast = game.execute(
                    CastSpell(
                        game.player1Id,
                        putAway,
                        listOf(
                            ChosenTarget.Spell(giant),
                            ChosenTarget.Card(bears, game.player1Id, Zone.GRAVEYARD),
                        )
                    )
                )
                withClue("cast should succeed: ${cast.error}") { cast.error shouldBe null }
                game.resolveStack()
                withClue("the shuffle is a 'you may'") { game.hasPendingDecision() shouldBe true }
                game.answerYesNo(true)

                game.isInGraveyard(2, "Hill Giant") shouldBe true
                withClue("only the targeted card goes into the library") {
                    game.findCardsInLibrary(1, "Grizzly Bears").size shouldBe 1
                    game.isInGraveyard(1, "Divination") shouldBe true
                }
                game.isInGraveyard(1, "Put Away") shouldBe true
            }

            test("declining the shuffle leaves the targeted card in the graveyard") {
                val game = setUp()
                game.castSpell(2, "Hill Giant").error shouldBe null
                game.passPriority()

                val giant = game.state.stack.first {
                    game.state.getEntity(it)?.get<CardComponent>()?.name == "Hill Giant"
                }
                val putAway = game.findCardsInHand(1, "Put Away").single()
                val bears = game.findCardsInGraveyard(1, "Grizzly Bears").single()

                game.execute(
                    CastSpell(
                        game.player1Id,
                        putAway,
                        listOf(
                            ChosenTarget.Spell(giant),
                            ChosenTarget.Card(bears, game.player1Id, Zone.GRAVEYARD),
                        )
                    )
                ).error shouldBe null
                game.resolveStack()
                game.answerYesNo(false)

                game.isInGraveyard(2, "Hill Giant") shouldBe true
                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            }

            test("with only a spell targeted it just counters, asking nothing") {
                val game = setUp()
                game.castSpell(2, "Hill Giant").error shouldBe null
                game.passPriority()

                val giant = game.state.stack.first {
                    game.state.getEntity(it)?.get<CardComponent>()?.name == "Hill Giant"
                }
                val putAway = game.findCardsInHand(1, "Put Away").single()

                game.execute(
                    CastSpell(game.player1Id, putAway, listOf(ChosenTarget.Spell(giant)))
                ).error shouldBe null
                game.resolveStack()

                game.hasPendingDecision() shouldBe false
                game.isInGraveyard(2, "Hill Giant") shouldBe true
                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                game.isInGraveyard(1, "Put Away") shouldBe true
            }
        }
    }
}

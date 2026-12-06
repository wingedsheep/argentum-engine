package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Suffer the Past (ROE #128) — {X}{B} instant: "Exile X target cards from target player's
 * graveyard. For each card exiled this way, that player loses 1 life and you gain 1 life."
 *
 * The card slot reads the player slot, so its targets are chosen through dependent selection — and
 * its count is the announced X, exactly.
 */
class SufferThePastScenarioTest : ScenarioTestBase() {
    init {
        fun board() = scenario()
            .withPlayers("Player", "Opponent")
            .withCardInHand(1, "Suffer the Past")
            .withLandsOnBattlefield(1, "Swamp", 6)
            .withCardInGraveyard(1, "Grizzly Bears")
            .withCardInGraveyard(2, "Ornithopter")
            .withCardInGraveyard(2, "Millstone")
            .withCardInGraveyard(2, "Hill Giant")
            .withActivePlayer(1)
            .withPriorityPlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.spell(): EntityId = state.getHand(player1Id)
            .first { state.getEntity(it)?.get<CardComponent>()?.name == "Suffer the Past" }
        fun TestGame.graveyardCards(player: EntityId) = state.getGraveyard(player)
            .map { ChosenTarget.Card(it, player, Zone.GRAVEYARD) }

        test("the card slot is offered as exactly X, and X is capped by the largest targetable graveyard") {
            val game = board()
            val offer = game.getLegalActions(1).first { (it.action as? CastSpell)?.cardId == game.spell() }
            val cards = offer.targetRequirements.shouldNotBeNull()[1]
            withClue("the card slot's count is the announced X") {
                cards.xConstrainsCount shouldBe true
                cards.xConstrainsCountExactly shouldBe true
            }
            withClue("six Swamps pay for X = 5, but no graveyard holds more than three cards") {
                offer.maxAffordableX shouldBe 3
            }
        }

        test("X = 2 exiles both chosen cards; that player loses 2 and you gain 2") {
            val game = board()
            val (ornithopter, millstone) = game.graveyardCards(game.player2Id).take(2)
            val cast = game.execute(CastSpell(
                game.player1Id, game.spell(), xValue = 2,
                targets = listOf(ChosenTarget.Player(game.player2Id), ornithopter, millstone),
            ))
            withClue("cast: ${cast.error}") { cast.error shouldBe null }
            game.resolveStack()

            game.state.getGraveyard(game.player2Id).size shouldBe 1
            game.state.getExile(game.player2Id).toSet() shouldBe setOf(ornithopter.cardId, millstone.cardId)
            game.getLifeTotal(2) shouldBe 18
            game.getLifeTotal(1) shouldBe 22
        }

        test("a target that left the graveyard isn't exiled this way, and isn't counted") {
            val game = board()
            val (ornithopter, millstone) = game.graveyardCards(game.player2Id).take(2)
            val cast = game.execute(CastSpell(
                game.player1Id, game.spell(), xValue = 2,
                targets = listOf(ChosenTarget.Player(game.player2Id), ornithopter, millstone),
            ))
            withClue("cast: ${cast.error}") { cast.error shouldBe null }
            // Millstone leaves the graveyard while the spell is on the stack: an illegal target.
            game.state = game.state.moveToZone(
                millstone.cardId,
                ZoneKey(game.player2Id, Zone.GRAVEYARD),
                ZoneKey(game.player2Id, Zone.LIBRARY),
            )
            game.resolveStack()

            game.state.getExile(game.player2Id) shouldBe listOf(ornithopter.cardId)
            game.getLifeTotal(2) shouldBe 19
            game.getLifeTotal(1) shouldBe 21
        }

        test("the number of card targets must equal X") {
            val game = board()
            val (ornithopter, millstone) = game.graveyardCards(game.player2Id).take(2)
            withClue("X = 2 with one card target is rejected") {
                game.execute(CastSpell(
                    game.player1Id, game.spell(), xValue = 2,
                    targets = listOf(ChosenTarget.Player(game.player2Id), ornithopter),
                )).error.shouldNotBeNull()
            }
            withClue("X = 1 with two card targets is rejected") {
                game.execute(CastSpell(
                    game.player1Id, game.spell(), xValue = 1,
                    targets = listOf(ChosenTarget.Player(game.player2Id), ornithopter, millstone),
                )).error.shouldNotBeNull()
            }
        }

        test("cards must come from the targeted player's graveyard") {
            val game = board()
            val bears = game.graveyardCards(game.player1Id).single()
            game.execute(CastSpell(
                game.player1Id, game.spell(), xValue = 1,
                targets = listOf(ChosenTarget.Player(game.player2Id), bears),
            )).error.shouldNotBeNull()
        }

        test("X = 0 targets only the player and changes no life total") {
            val game = board()
            val cast = game.execute(CastSpell(
                game.player1Id, game.spell(), xValue = 0,
                targets = listOf(ChosenTarget.Player(game.player2Id)),
            ))
            withClue("cast: ${cast.error}") { cast.error shouldBe null }
            game.resolveStack()
            game.state.getGraveyard(game.player2Id).size shouldBe 3
            game.getLifeTotal(2) shouldBe 20
            game.getLifeTotal(1) shouldBe 20
        }
    }
}

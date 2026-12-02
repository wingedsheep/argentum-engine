package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.MayLookAtInExileComponent
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.engine.view.Visibility
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.PipelineBuilder
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.LookAudience
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldHaveSize

/**
 * Who may look at a card exiled face down (CR 406.3): nobody by default, whatever they knew about
 * it before; a player the same effect instructed to look at it, until it leaves exile or its pile
 * is shuffled.
 */
class FaceDownExileKnowledgeTest : ScenarioTestBase() {

    private fun sorcery(name: String, steps: PipelineBuilder.() -> Unit) = card(name) {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Effects.Pipeline(block = steps) }
    }

    private val blind = sorcery("Blind Exile Test") {
        val top = gather(CardSource.TopOfLibrary(1), lookAudience = LookAudience.None)
        exile(top, faceDown = FaceDownMode.HIDDEN)
    }
    private val look = sorcery("Look And Exile Test") {
        val top = gather(CardSource.TopOfLibrary(1))
        exile(top, faceDown = FaceDownMode.HIDDEN)
    }
    private val opponentLooks = sorcery("Opponent Looks Test") {
        val top = gather(CardSource.TopOfLibrary(1), lookAudience = LookAudience.Opponent)
        exile(top, faceDown = FaceDownMode.HIDDEN)
    }
    private val randomPile = sorcery("Random Pile Test") {
        val top = gather(CardSource.TopOfLibrary(2))
        move(top, CardDestination.ToZone(Zone.EXILE), order = CardOrder.Random, faceDown = FaceDownMode.HIDDEN)
    }
    private val shuffledPile = sorcery("Shuffled Pile Test") {
        val top = gather(CardSource.TopOfLibrary(2))
        exile(top, faceDown = FaceDownMode.HIDDEN)
        shufflePile(listOf(top))
    }
    private val lookThenPickUp = sorcery("Look And Pick Up Test") {
        val top = gather(CardSource.TopOfLibrary(1))
        exile(top, faceDown = FaceDownMode.HIDDEN)
        toGraveyard(top)
    }

    private fun TestGame.lookers(card: EntityId): List<EntityId> {
        val visibility = Visibility(cardRegistry, conditionEvaluator = PredicateEvaluator(cardRegistry = cardRegistry).conditions)
        return state.turnOrder.filter { visibility.isCardIdentityVisibleTo(state, Zone.EXILE, card, it) }
    }

    /** Both players already know every library card of player 1; cast [name] and return what it exiled. */
    private fun cast(name: String): Pair<TestGame, List<EntityId>> {
        val game = scenario()
            .withPlayers("Player1", "Player2")
            .withCardInHand(1, name)
            .withCardInLibrary(1, "Grizzly Bears")
            .withCardInLibrary(1, "Hill Giant")
            .withCardInLibrary(1, "Forest")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        for (card in game.state.getLibrary(game.player1Id)) {
            game.state = game.state.updateEntity(card) { it.with(RevealedToComponent(setOf(game.player1Id, game.player2Id))) }
        }
        game.castSpell(1, name)
        game.resolveStack()
        val exiled = game.state.getExile(game.player1Id).filter { game.state.getEntity(it)!!.has<FaceDownComponent>() }
        return game to exiled
    }

    init {
        listOf(blind, look, opponentLooks, randomPile, shuffledPile, lookThenPickUp).forEach(cardRegistry::register)

        test("what players knew before the exile doesn't let them look at the face-down card") {
            val (game, exiled) = cast("Blind Exile Test")
            game.lookers(exiled.single()).shouldBeEmpty()
        }

        test("the player told to look at the card keeps looking; everyone else's older knowledge ends") {
            val (game, exiled) = cast("Look And Exile Test")
            game.lookers(exiled.single()) shouldContainExactlyInAnyOrder listOf(game.player1Id)
        }

        test("the look belongs to whoever the effect showed the card to") {
            val (game, exiled) = cast("Opponent Looks Test")
            game.lookers(exiled.single()) shouldContainExactlyInAnyOrder listOf(game.player2Id)
        }

        test("a pile shuffled on its way into exile is hidden from the player who looked") {
            val (game, exiled) = cast("Random Pile Test")
            exiled shouldHaveSize 2
            exiled.flatMap { game.lookers(it) }.shouldBeEmpty()
        }

        test("shuffling a pile already in exile ends the look") {
            val (game, exiled) = cast("Shuffled Pile Test")
            exiled shouldHaveSize 2
            exiled.flatMap { game.lookers(it) }.shouldBeEmpty()
        }

        test("the look ends as the card leaves exile") {
            val (game, _) = cast("Look And Pick Up Test")
            game.state.getGraveyard(game.player1Id)
                .filter { game.state.getEntity(it)!!.has<MayLookAtInExileComponent>() }
                .shouldBeEmpty()
        }
    }
}

package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SubmitDecision
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.ints.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * A spell's own activated ability while it is on the stack, open to any player (Lightning Storm's
 * "Discard a land card: put two charge counters on this. You may choose a new target for it").
 * The AI is player 1, Alice.
 */
class LightningStormAiTest : ScenarioTestBase() {

    private data class Seat(val life: Int = 20, val lands: Int = 0, val creatures: List<String> = emptyList())

    /** [caster] casts Lightning Storm at [target], and the AI has priority over it. */
    private fun storm(caster: Int, me: Seat, foe: Seat, target: TestGame.() -> ChosenTarget): TestGame {
        val builder = scenario().withPlayers("Alice", "Bob")
            .withCardInHand(caster, "Lightning Storm")
            .withLandsOnBattlefield(caster, "Mountain", 3)
            .withLifeTotal(1, me.life).withLifeTotal(2, foe.life)
            .withActivePlayer(caster)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        listOf(1 to me, 2 to foe).forEach { (number, seat) ->
            repeat(seat.lands) { builder.withCardInHand(number, "Mountain") }
            seat.creatures.forEach { builder.withCardOnBattlefield(number, it) }
            repeat(5) { builder.withCardInLibrary(number, "Mountain") }
        }
        val game = builder.build()
        val casterId = if (caster == 1) game.player1Id else game.player2Id
        val spell = game.state.getHand(casterId).single { game.state.getEntity(it)?.get<CardComponent>()?.name == "Lightning Storm" }
        game.execute(CastSpell(casterId, spell, listOf(game.target()))).error shouldBe null
        if (caster == 2) game.passPriority().error shouldBe null
        game.state.priorityPlayerId shouldBe game.player1Id
        return game
    }

    private fun TestGame.ai() = AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE)

    /** Plays the stack out, the opponent only passing unless [foe] plays for it; the AI's actions in order. */
    private fun TestGame.playOut(foe: AIPlayer? = null): List<GameAction> {
        val ai = ai()
        val taken = mutableListOf<GameAction>()
        repeat(60) {
            val decision = state.pendingDecision
            if (state.gameOver || state.stack.isEmpty() && decision == null) return taken
            val seat = decision?.playerId ?: state.priorityPlayerId!!
            val player = if (seat == player1Id) ai else foe
            val action = when {
                decision != null -> SubmitDecision(seat, player!!.respondToDecision(state, decision))
                else -> player?.chooseAction(state) ?: PassPriority(seat)
            }
            if (seat == player1Id) taken += action
            execute(action).error shouldBe null
        }
        error("still going: $taken")
    }

    private fun List<GameAction>.activations() = count { it is ActivateAbility }
    private fun player(id: EntityId) = ChosenTarget.Player(id)
    private fun TestGame.permanent(name: String) = ChosenTarget.Permanent(findPermanent(name)!!)

    init {
        test("its caster discards exactly the lands that make it lethal") {
            val game = storm(1, me = Seat(lands = 3), foe = Seat(life = 5, creatures = listOf("Force of Nature"))) { player(player2Id) }
            game.playOut().activations() shouldBe 1
            game.getLifeTotal(2) shouldBe 0
        }

        test("its caster discards a land to kill the creature it is aimed at") {
            val game = storm(1, me = Seat(lands = 1), foe = Seat(creatures = listOf("Serra Angel"))) { permanent("Serra Angel") }
            game.playOut().activations() shouldBe 1
            game.isOnBattlefield("Serra Angel") shouldBe false
        }

        test("its caster keeps the lands when it kills its target anyway") {
            val game = storm(1, me = Seat(lands = 3), foe = Seat(creatures = listOf("Grizzly Bears"))) { permanent("Grizzly Bears") }
            game.playOut().activations() shouldBe 0
            game.isOnBattlefield("Grizzly Bears") shouldBe false
        }

        test("its caster moves it to a bigger creature the land lets it kill") {
            val game = storm(1, me = Seat(lands = 1), foe = Seat(creatures = listOf("Grizzly Bears", "Force of Nature"))) { permanent("Grizzly Bears") }
            game.playOut().activations() shouldBe 1
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isOnBattlefield("Force of Nature") shouldBe false
        }

        test("its caster doesn't feed it land after land for face damage that finishes nobody") {
            storm(1, me = Seat(lands = 3), foe = Seat()) { player(player2Id) }.playOut().activations() shouldBeLessThan 2
        }

        test("two players redirecting it at each other stop when the lands run out") {
            val game = storm(2, me = Seat(life = 5, lands = 3), foe = Seat(life = 5, lands = 3)) { player(player1Id) }
            game.playOut(foe = AIPlayer.create(cardRegistry, game.player2Id, AiProfile.LIVE)).activations() shouldBe 3
            game.getLifeTotal(2) shouldBe 5
        }

        test("two lands to reach lethal") {
            val game = storm(1, me = Seat(lands = 3), foe = Seat(life = 7)) { player(player2Id) }
            game.playOut().activations() shouldBe 2
            game.getLifeTotal(2) shouldBe 0
        }

        test("a harmless one at their own creature is left alone") {
            val game = storm(2, me = Seat(lands = 2), foe = Seat(creatures = listOf("Grizzly Bears"))) { permanent("Grizzly Bears") }
            game.playOut().activations() shouldBe 0
        }

        test("one land saves the AI from a lethal one, which goes to their side") {
            val game = storm(2, me = Seat(life = 3, lands = 1), foe = Seat(creatures = listOf("Serra Angel"))) { player(player1Id) }
            game.playOut().activations() shouldBe 1
            game.getLifeTotal(1) shouldBe 3
            game.isOnBattlefield("Serra Angel") shouldBe false
        }

        test("one land saves the AI's creature") {
            val game = storm(2, me = Seat(lands = 2, creatures = listOf("Serra Angel")), foe = Seat(creatures = listOf("Hill Giant"))) { permanent("Serra Angel") }
            game.playOut().activations() shouldBe 1
            game.isOnBattlefield("Serra Angel") shouldBe true
            game.getLifeTotal(1) shouldBe 20
        }

        test("asked for the new target, it takes what the damage is worth most on") {
            fun pick(foe: Seat): Pair<TestGame, List<EntityId>> {
                val game = storm(1, me = Seat(lands = 1, creatures = listOf("Force of Nature")), foe = foe) { player(player2Id) }
                game.execute(game.discardALand()).error shouldBe null
                repeat(2) { game.passPriority().error shouldBe null }
                val decision = game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
                return game to game.ai().respondToDecision(game.state, decision).shouldBeInstanceOf<CardsSelectedResponse>().selectedCards
            }
            pick(Seat(life = 5, creatures = listOf("Serra Angel"))).let { (game, picked) -> picked shouldContainExactly listOf(game.player2Id) }
            pick(Seat(creatures = listOf("Serra Angel"))).let { (game, picked) -> picked shouldContainExactly listOf(game.findPermanent("Serra Angel")!!) }
        }
    }

    private fun TestGame.discardALand(): ActivateAbility {
        val offer = LegalActionEnumerator.create(cardRegistry).enumerate(state, player1Id)
            .single { (it.action as? ActivateAbility)?.sourceId == state.stack.single() }
        return (offer.action as ActivateAbility).copy(
            costPayment = AdditionalCostPayment(discardedCards = offer.additionalCostInfo!!.validDiscardTargets.take(1)),
        )
    }
}

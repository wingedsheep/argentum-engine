package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.FireJuggler
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Fire Juggler (MOR #90) — "Whenever this creature becomes blocked, clash with an opponent. If you
 * win, this creature deals 4 damage to each creature blocking it."
 *
 * Pins the wiring: the becomes-blocked trigger runs a real clash (both players answer their
 * top-or-bottom prompt), and the 4 damage lands only on a win and only on the Juggler's own
 * blockers — not on a creature blocking a different attacker.
 */
class FireJugglerScenarioTest : FunSpec({

    // {5} and {0} fillers rig the clash outcome via each library's top card.
    val Boulder = com.wingedsheep.sdk.dsl.card("Clash Boulder") {
        manaCost = "{5}"; typeLine = "Artifact"; oracleText = ""
    }
    val Pebble = com.wingedsheep.sdk.dsl.card("Clash Pebble") {
        manaCost = "{0}"; typeLine = "Artifact"; oracleText = ""
    }

    /** Answer both clash prompts, leaving each revealed card on top. */
    fun GameTestDriver.answerClash(): List<EntityId> {
        val asked = mutableListOf<EntityId>()
        repeat(4) {
            val decision = pendingDecision as? SelectCardsDecision ?: return asked
            asked += decision.playerId
            submitDecision(decision.playerId, CardsSelectedResponse(decision.id, emptyList()))
        }
        return asked
    }

    /**
     * Juggler and Savannah Lions attack; two Centaur Coursers (3/3) block the Juggler and a third
     * blocks the Lions. Resolves the becomes-blocked trigger through the clash and returns the
     * players who were asked to place their revealed card.
     */
    fun runCombat(attackerTop: String, defenderTop: String): Pair<GameTestDriver, List<EntityId>> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(FireJuggler, Boulder, Pebble))
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingPlayer = 0)
        val attacker = d.player1
        val defender = d.player2

        val juggler = d.putCreatureOnBattlefield(attacker, "Fire Juggler")
        d.removeSummoningSickness(juggler)
        val lions = d.putCreatureOnBattlefield(attacker, "Savannah Lions")
        d.removeSummoningSickness(lions)
        val courserA = d.putCreatureOnBattlefield(defender, "Centaur Courser")
        val courserB = d.putCreatureOnBattlefield(defender, "Centaur Courser")
        val courserC = d.putCreatureOnBattlefield(defender, "Centaur Courser")

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.putCardOnTopOfLibrary(attacker, attackerTop)
        d.putCardOnTopOfLibrary(defender, defenderTop)

        d.declareAttackers(attacker, listOf(juggler, lions), defender).error shouldBe null
        d.bothPass()
        d.declareBlockers(
            defender,
            mapOf(courserA to listOf(juggler), courserB to listOf(juggler), courserC to listOf(lions))
        ).error shouldBe null

        withClue("only the Juggler's becomes-blocked trigger is on the stack") { d.stackSize shouldBe 1 }
        d.bothPass() // trigger resolves into the clash
        val asked = d.answerClash()
        d.state.step shouldBe Step.DECLARE_BLOCKERS
        return d to asked
    }

    fun GameTestDriver.coursersOnBattlefield(): Int =
        getCreatures(player2).count {
            state.getEntity(it)?.get<CardComponent>()?.name == "Centaur Courser"
        }

    test("winning the clash deals 4 to each creature blocking it, and only its blockers") {
        val (d, asked) = runCombat(attackerTop = "Clash Boulder", defenderTop = "Clash Pebble")

        withClue("clash is a two-player action — both players place their revealed card") {
            asked shouldBe listOf(d.player1, d.player2)
        }
        withClue("both of the Juggler's 3/3 blockers died before combat damage; the Lions' blocker lives") {
            d.coursersOnBattlefield() shouldBe 1
        }
        d.getGraveyardCardNames(d.player2).count { it == "Centaur Courser" } shouldBe 2
        d.getGraveyardCardNames(d.player1) shouldNotContain "Fire Juggler"
    }

    test("losing the clash deals no damage to its blockers") {
        val (d, _) = runCombat(attackerTop = "Clash Pebble", defenderTop = "Clash Boulder")

        d.coursersOnBattlefield() shouldBe 3
        d.getGraveyardCardNames(d.player2) shouldNotContain "Centaur Courser"
    }

    test("a tie is not a win") {
        val (d, _) = runCombat(attackerTop = "Clash Pebble", defenderTop = "Clash Pebble")

        d.coursersOnBattlefield() shouldBe 3
        d.getGraveyardCardNames(d.player2) shouldNotContain "Centaur Courser"
    }
})

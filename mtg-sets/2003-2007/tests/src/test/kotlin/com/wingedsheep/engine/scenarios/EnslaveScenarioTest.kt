package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Enslave (PLC #70) — {4}{B}{B} Enchantment — Aura.
 *
 *   Enchant creature
 *   You control enchanted creature.
 *   At the beginning of your upkeep, enchanted creature deals 1 damage to its owner.
 *
 * Blighted Agent has infect, so poison counters (not life loss) show that the creature — as it last
 * existed, if it has left — and not the Aura or the card in the graveyard is the damage source.
 */
class EnslaveScenarioTest : ScenarioTestBase() {

    private fun TestGame.poison(player: Int): Int =
        state.getEntity(if (player == 1) player1Id else player2Id)
            ?.get<CountersComponent>()?.getCount(CounterType.POISON) ?: 0

    private fun TestGame.passToNextUpkeep() {
        passUntilPhase(Phase.ENDING, Step.END)
        passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
    }

    private fun enslaved(
        host: String = "Blighted Agent",
        token: Boolean = false,
        hand: List<String> = emptyList(),
    ): TestGame {
        val builder = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(2, host, isToken = token)
            .withCardAttachedTo(1, "Enslave", host)
            .withLandsOnBattlefield(1, "Swamp", 3)
            .withLandsOnBattlefield(1, "Plains", 1)
            .withLandsOnBattlefield(1, "Forest", 2)
            .withActivePlayer(2)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        hand.forEach { builder.withCardInHand(1, it) }
        repeat(3) {
            builder.withCardInLibrary(1, "Swamp")
            builder.withCardInLibrary(2, "Forest")
        }
        return builder.build().also {
            it.passToNextUpkeep()
            it.state.activePlayerId shouldBe it.player1Id
            it.state.stack.size shouldBe 1
        }
    }

    init {
        test("you control the creature, and on your upkeep it deals 1 damage to its owner") {
            val game = enslaved(host = "Grizzly Bears")
            game.state.projectedState.getController(game.findPermanent("Grizzly Bears")!!) shouldBe game.player1Id
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 19
            game.getLifeTotal(1) shouldBe 20
        }

        test("the creature is the source: infect damage gives its owner a poison counter") {
            val game = enslaved()
            game.resolveStack()

            game.poison(2) shouldBe 1
            game.getLifeTotal(2) shouldBe 20
        }

        test("the creature destroyed in response still deals the damage, as it last existed") {
            val game = enslaved(hand = listOf("Murder"))
            game.castSpell(1, "Murder", game.findPermanent("Blighted Agent")!!).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Blighted Agent") shouldBe true
            game.isInGraveyard(1, "Enslave") shouldBe true
            game.poison(2) shouldBe 1
            game.getLifeTotal(2) shouldBe 20
        }

        test("a token destroyed in response still deals the damage to its owner") {
            val game = enslaved(token = true, hand = listOf("Murder"))
            game.castSpell(1, "Murder", game.findPermanent("Blighted Agent")!!).error shouldBe null
            game.resolveStack()

            game.findPermanent("Blighted Agent") shouldBe null
            game.poison(2) shouldBe 1
        }

        test("with the Aura destroyed in response, the creature it enchanted deals the damage") {
            val game = enslaved(hand = listOf("Naturalize"))
            game.castSpell(1, "Naturalize", game.findPermanent("Enslave")!!).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Enslave") shouldBe true
            game.state.projectedState.getController(game.findPermanent("Blighted Agent")!!) shouldBe game.player2Id
            game.poison(2) shouldBe 1
        }

        test("the Aura, then a token host, both destroyed in response: the token's last-known information still answers") {
            val game = enslaved(token = true, hand = listOf("Naturalize", "Murder"))
            val agent = game.findPermanent("Blighted Agent")!!
            game.castSpell(1, "Murder", agent).error shouldBe null
            game.castSpell(1, "Naturalize", game.findPermanent("Enslave")!!).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Enslave") shouldBe true
            game.findPermanent("Blighted Agent") shouldBe null
            game.poison(2) shouldBe 1
        }

        test("a blinked creature is a new object: the one Enslave enchanted deals the damage, with the infect it had") {
            val game = enslaved(host = "Pestilent Souleater", hand = listOf("Cloudshift"))
            val souleater = game.findPermanent("Pestilent Souleater")!!
            val infect = cardRegistry.requireCard("Pestilent Souleater").script.activatedAbilities.single().id
            game.execute(ActivateAbility(game.player1Id, souleater, infect)).error shouldBe null
            game.passPriority()
            game.passPriority()
            game.state.projectedState.hasKeyword(souleater, Keyword.INFECT) shouldBe true
            game.castSpell(1, "Cloudshift", souleater).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(1, "Enslave") shouldBe true
            val returned = game.findPermanent("Pestilent Souleater")!!
            game.state.projectedState.getController(returned) shouldBe game.player1Id
            game.state.projectedState.hasKeyword(returned, Keyword.INFECT) shouldBe false
            game.poison(2) shouldBe 1
            game.getLifeTotal(2) shouldBe 20
        }
    }
}

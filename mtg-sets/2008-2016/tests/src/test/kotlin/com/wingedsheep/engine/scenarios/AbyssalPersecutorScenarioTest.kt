package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.wwk.cards.AbyssalPersecutor
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe

/**
 * Abyssal Persecutor {2}{B}{B} — Creature — Demon 6/6.
 *
 * "Flying, trample. You can't win the game and your opponents can't lose the game."
 *
 * Pins both halves against their scope: an opponent at 0 or less life, or told by an effect that
 * they lose, stays in the game while the Persecutor is out, and loses to the state-based action the
 * moment it leaves (ruling: its controller then wins). Its controller's own "you win the game" does
 * nothing, yet the controller is not shielded — they still lose at 0 life — and the opponents' win
 * effects still work.
 */
class AbyssalPersecutorScenarioTest : FunSpec({

    val drain = card("Persecution Drain") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.LoseLife(30, EffectTarget.Controller) }
    }

    val forfeit = card("Persecution Forfeit") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.LoseGame(EffectTarget.Controller) }
    }

    val triumph = card("Persecution Triumph") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.WinGame(EffectTarget.Controller) }
    }

    val slay = card("Persecution Slay") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.Destroy(target(TargetFilter.Creature)) }
    }

    val theft = card("Persecution Theft") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.GainControl(target(TargetFilter.Creature)) }
    }

    // Turn to Frog's lasting half: the enchanted creature loses all abilities.
    val frog = card("Persecution Frog") {
        manaCost = "{0}"
        typeLine = "Enchantment — Aura"
        auraTarget = TargetObject(filter = TargetFilter.Creature)
        staticAbility { ability = LoseAllAbilities(Filters.EnchantedCreature) }
    }

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(AbyssalPersecutor, drain, forfeit, triumph, slay, theft, frog))
        initMirrorMatch(deck = Deck.of("Swamp" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.cast(player: EntityId, name: String, targets: List<EntityId> = emptyList()) {
        val holder = state.priorityPlayerId
        if (holder != null && holder != player) passPriority(holder)
        castSpell(player, putCardInHand(player, name), targets).outcome shouldBe Outcome.Done
        var guard = 0
        while (!state.gameOver && state.stack.isNotEmpty() && guard++ < 10) bothPass()
    }

    test("an opponent at 0 or less life stays in until the Persecutor leaves, then loses") {
        val d = driver()
        val persecutor = d.putCreatureOnBattlefield(d.player1, "Abyssal Persecutor")

        d.cast(d.player2, "Persecution Drain")
        d.getLifeTotal(d.player2) shouldBe -10
        d.state.gameOver.shouldBeFalse()

        d.cast(d.player1, "Persecution Slay", listOf(persecutor))
        d.state.gameOver.shouldBeTrue()
        d.state.winnerId shouldBe d.player1
    }

    test("an opponent's 'you lose the game' effect does nothing while it is out") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player1, "Abyssal Persecutor")

        d.cast(d.player2, "Persecution Forfeit")
        d.state.gameOver.shouldBeFalse()
    }

    test("its controller can't win the game") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player1, "Abyssal Persecutor")

        d.cast(d.player1, "Persecution Triumph")
        d.state.gameOver.shouldBeFalse()
        d.state.winnerId shouldBe null
    }

    test("its controller is not shielded: they still lose at 0 life, and opponents can still win") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player1, "Abyssal Persecutor")
        d.cast(d.player1, "Persecution Drain")
        d.state.gameOver.shouldBeTrue()
        d.state.winnerId shouldBe d.player2

        val d2 = driver()
        d2.putCreatureOnBattlefield(d2.player1, "Abyssal Persecutor")
        d2.cast(d2.player2, "Persecution Triumph")
        d2.state.gameOver.shouldBeTrue()
        d2.state.winnerId shouldBe d2.player2
    }

    test("stripped of its abilities, it no longer keeps an opponent at 0 life in the game") {
        val d = driver()
        val persecutor = d.putCreatureOnBattlefield(d.player1, "Abyssal Persecutor")
        d.cast(d.player2, "Persecution Drain")
        d.state.gameOver.shouldBeFalse()

        d.cast(d.player1, "Persecution Frog", listOf(persecutor))
        d.state.gameOver.shouldBeTrue()
        d.state.winnerId shouldBe d.player1
    }

    test("both halves follow its current controller") {
        val d = driver()
        val persecutor = d.putCreatureOnBattlefield(d.player1, "Abyssal Persecutor")
        d.cast(d.player2, "Persecution Theft", listOf(persecutor))

        // Now player1 is the opponent who can't lose, and player2 the controller who can't win.
        d.cast(d.player1, "Persecution Drain")
        d.getLifeTotal(d.player1) shouldBe -10
        d.state.gameOver.shouldBeFalse()

        d.cast(d.player2, "Persecution Triumph")
        d.state.gameOver.shouldBeFalse()
    }
})

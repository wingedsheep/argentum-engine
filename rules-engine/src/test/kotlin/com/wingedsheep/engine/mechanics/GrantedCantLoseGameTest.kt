package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCantLoseGame
import com.wingedsheep.sdk.scripting.GrantCantWinGame
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe

/**
 * "Equipped/enchanted creature has 'You can't lose the game and your opponents can't win the
 * game'" (Cloudsteel Kirin). The printed form (Platinum Angel) is stamped as a marker at entry;
 * a *granted* one only exists in projection, so these pin that every loss/win reader sees it:
 * the creature's controller is "you", the lock follows the grant, and it ends with it.
 *
 * A resolved spell may also hand the grant to its *player* for a duration (Angel's Grace: "You
 * can't lose the game this turn and your opponents can't win the game this turn", CR 611.2): there
 * is no object to carry it, so the holder is the player, who is its "you".
 */
class GrantedCantLoseGameTest : FunSpec({

    val ward = card("Lockward Aura") {
        manaCost = "{0}"
        typeLine = "Enchantment — Aura"
        auraTarget = TargetObject(filter = TargetFilter.Creature)
        staticAbility { ability = GrantStaticAbility(GrantCantLoseGame(), filter = Filters.EnchantedCreature) }
        staticAbility { ability = GrantStaticAbility(GrantCantWinGame(), filter = Filters.EnchantedCreature) }
    }

    val host = card("Lockward Host") {
        manaCost = "{0}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
    }

    val loseThirty = card("Lockward Lifeloss") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.LoseLife(30, EffectTarget.Controller) }
    }

    val victory = card("Lockward Victory") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.WinGame(EffectTarget.Controller) }
    }

    val disenchant = card("Lockward Disenchant") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter(GameObjectFilter.Enchantment))
            effect = Effects.Destroy(t)
        }
    }

    // The resolved-effect route (The Book of Exalted Deeds): "Target creature gains 'You can't lose
    // the game and your opponents can't win the game.'" — recorded in grantedStaticAbilities.
    val blessing = card("Lockward Blessing") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.GrantStaticAbility(GrantCantLoseGame(), t, Duration.Permanent) then
                Effects.GrantStaticAbility(GrantCantWinGame(), t, Duration.Permanent)
        }
    }

    val shatter = card("Lockward Murder") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.Destroy(target(TargetFilter.Creature)) }
    }

    // The inverted pair (Abyssal Persecutor's text) granted to the enchanted creature: the scope is
    // read off the projected grant, relative to the holder's controller.
    val curse = card("Lockward Curse") {
        manaCost = "{0}"
        typeLine = "Enchantment — Aura"
        auraTarget = TargetObject(filter = TargetFilter.Creature)
        staticAbility { ability = GrantStaticAbility(GrantCantLoseGame(Player.EachOpponent), filter = Filters.EnchantedCreature) }
        staticAbility { ability = GrantStaticAbility(GrantCantWinGame(Player.You), filter = Filters.EnchantedCreature) }
    }

    // The player-held route (Angel's Grace): the grant lands on the caster for the turn.
    val grace = card("Lockward Grace") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            effect = Effects.GrantStaticAbility(GrantCantLoseGame(), EffectTarget.Controller, Duration.EndOfTurn) then
                Effects.GrantStaticAbility(GrantCantWinGame(), EffectTarget.Controller, Duration.EndOfTurn)
        }
    }

    val drawFive = card("Lockward Draw") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell { effect = Effects.DrawCards(5, EffectTarget.Controller) }
    }

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(ward, host, loseThirty, victory, disenchant, blessing, shatter, curse, grace, drawFive))
        initMirrorMatch(deck = Deck.of("Plains" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.cast(player: EntityId, name: String, targets: List<EntityId> = emptyList()) {
        val holder = state.priorityPlayerId
        if (holder != null && holder != player) passPriority(holder)
        castSpell(player, putCardInHand(player, name), targets).outcome shouldBe Outcome.Done
        var guard = 0
        while (!state.gameOver && state.stack.isNotEmpty() && guard++ < 10) bothPass()
    }

    test("the enchanted creature's controller can't lose, and stops being protected when the grant ends") {
        val d = driver()
        val creature = d.putCreatureOnBattlefield(d.player1, "Lockward Host")
        d.cast(d.player1, "Lockward Aura", listOf(creature))

        d.cast(d.player1, "Lockward Lifeloss")
        d.getLifeTotal(d.player1) shouldBe -10
        d.state.gameOver.shouldBeFalse()

        val aura = d.state.getBattlefield().single { d.state.getEntity(it)?.get<CardComponent>()?.name == "Lockward Aura" }
        d.cast(d.player2, "Lockward Disenchant", listOf(aura))
        d.state.gameOver.shouldBeTrue()
        d.state.winnerId shouldBe d.player2
    }

    test("'you' is the holder's controller, not the granting permanent's") {
        val d = driver()
        val theirs = d.putCreatureOnBattlefield(d.player2, "Lockward Host")
        d.cast(d.player1, "Lockward Aura", listOf(theirs))

        // player1 controls the Aura but not the creature: no protection for them.
        d.cast(d.player1, "Lockward Lifeloss")
        d.state.gameOver.shouldBeTrue()
        d.state.winnerId shouldBe d.player2
    }

    test("an opponent of the holder's controller can't win the game") {
        val d = driver()
        val creature = d.putCreatureOnBattlefield(d.player1, "Lockward Host")
        d.cast(d.player1, "Lockward Aura", listOf(creature))

        d.cast(d.player2, "Lockward Victory")
        d.state.gameOver.shouldBeFalse()
        d.state.winnerId shouldBe null
    }

    test("a resolved-effect grant protects the creature's controller until the creature leaves") {
        val d = driver()
        val creature = d.putCreatureOnBattlefield(d.player1, "Lockward Host")
        d.cast(d.player1, "Lockward Blessing", listOf(creature))

        d.cast(d.player2, "Lockward Victory")
        d.state.gameOver.shouldBeFalse()

        d.cast(d.player1, "Lockward Lifeloss")
        d.getLifeTotal(d.player1) shouldBe -10
        d.state.gameOver.shouldBeFalse()

        d.cast(d.player2, "Lockward Murder", listOf(creature))
        d.state.gameOver.shouldBeTrue()
        d.state.winnerId shouldBe d.player2
    }

    test("a granted 'your opponents can't lose / you can't win' reaches from the holder's controller") {
        val d = driver()
        val creature = d.putCreatureOnBattlefield(d.player1, "Lockward Host")
        d.cast(d.player1, "Lockward Curse", listOf(creature))

        // The holder's controller is not shielded…
        d.cast(d.player2, "Lockward Lifeloss")
        d.getLifeTotal(d.player2) shouldBe -10
        d.state.gameOver.shouldBeFalse()

        // …and can't win.
        d.cast(d.player1, "Lockward Victory")
        d.state.gameOver.shouldBeFalse()

        val aura = d.state.getBattlefield().single { d.state.getEntity(it)?.get<CardComponent>()?.name == "Lockward Curse" }
        d.cast(d.player2, "Lockward Disenchant", listOf(aura))
        d.state.gameOver.shouldBeTrue()
        d.state.winnerId shouldBe d.player1
    }

    test("a player-held grant keeps its holder in the game this turn, and the loss lands once the turn ends") {
        val d = driver()
        val active = d.state.activePlayerId!!
        val other = d.state.getOpponents(active).single()
        d.cast(active, "Lockward Grace")

        d.cast(active, "Lockward Lifeloss")
        d.getLifeTotal(active) shouldBe -10
        d.state.gameOver.shouldBeFalse()

        // The grant ends in the cleanup step; the next state-based-action check takes the player out.
        runCatching { d.passPriorityUntil(Step.UPKEEP, other) }
        d.state.gameOver.shouldBeTrue()
        d.state.winnerId shouldBe other
    }

    test("a player-held grant stops an opponent winning and covers every way of losing, not just life") {
        val d = driver()
        val active = d.state.activePlayerId!!
        val other = d.state.getOpponents(active).single()
        d.cast(active, "Lockward Grace")

        d.cast(other, "Lockward Victory")
        d.state.gameOver.shouldBeFalse()
        d.state.winnerId shouldBe null

        // Drawing from an empty library (CR 704.5b) doesn't end the game either.
        val library = ZoneKey(active, Zone.LIBRARY)
        d.replaceState(d.state.getZone(library).fold(d.state) { s, id -> s.removeFromZone(library, id) })
        d.cast(active, "Lockward Draw")
        d.state.gameOver.shouldBeFalse()
    }

    test("a player-held grant reaches only its holder") {
        val d = driver()
        val active = d.state.activePlayerId!!
        val other = d.state.getOpponents(active).single()
        d.cast(active, "Lockward Grace")

        d.cast(other, "Lockward Lifeloss")
        d.state.gameOver.shouldBeTrue()
        d.state.winnerId shouldBe active
    }
})

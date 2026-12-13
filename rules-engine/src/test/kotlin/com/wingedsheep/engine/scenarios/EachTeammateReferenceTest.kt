package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Format
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * [Player.EachTeammate] — "each of your teammates": never you, never an opponent (CR 102.3), nobody
 * outside team play, and only teammates still in the game. Pins the reference in each kind of slot it
 * fans out in: a `PlayerRef` effect target, a `ForEachPlayer` loop, a player count, an event pattern
 * and a step trigger.
 */
class EachTeammateReferenceTest : FunSpec({

    fun sorcery(name: String, effect: com.wingedsheep.sdk.scripting.effects.Effect) = card(name) {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { this.effect = effect }
    }
    val lose = sorcery("Teammates Lose One", Effects.LoseLife(1, EffectTarget.PlayerRef(Player.EachTeammate)))
    val loop = sorcery("Teammates Gain Two", Effects.ForEachPlayer(Player.EachTeammate, Effects.GainLife(2)))
    val count = sorcery("Count Teammates", Effects.GainLife(DynamicAmounts.playerCount(Player.EachTeammate)))
    val gainThree = sorcery("Gain Three", Effects.GainLife(3))
    val lifeWatcher = card("Teammate Life Watcher") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.player(Player.EachTeammate).gainsLife()
            effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.EachOpponent))
        }
    }
    val upkeepWatcher = card("Teammate Upkeep Watcher") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.player(Player.EachTeammate).beginningOf(Step.UPKEEP)
            effect = Effects.GainLife(1)
        }
    }

    val extra = listOf(lose, loop, count, gainThree, lifeWatcher, upkeepWatcher)

    /** Two teams of three, seated alternately: 0, 2, 4 against 1, 3, 5. */
    fun teamGame(): Pair<GameTestDriver, List<EntityId>> {
        val d = GameTestDriver().apply { registerCards(TestCards.all + extra) }
        val players = d.initMultiplayer(
            List(6) { Deck.of("Swamp" to 40) },
            format = Format.TeamVsTeam(),
            teams = listOf(listOf(0, 2, 4), listOf(1, 3, 5)),
            startingPlayer = 0,
        )
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d to players
    }

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while (stackSize > 0 && guard++ < 40) passPriority(state.priorityPlayerId!!)
    }

    fun GameTestDriver.castAndResolve(caster: EntityId, name: String) {
        castSpell(caster, putCardInHand(caster, name)).error shouldBe null
        resolveStack()
    }

    fun GameTestDriver.lives(players: List<EntityId>) = players.map { getLifeTotal(it) }

    test("a PlayerRef effect reaches every teammate, not you or your opponents") {
        val (d, players) = teamGame()
        d.castAndResolve(players[0], "Teammates Lose One")
        d.lives(players) shouldBe listOf(20, 20, 19, 20, 19, 20)
    }

    test("a ForEachPlayer loop runs once per teammate, rebinding you to each") {
        val (d, players) = teamGame()
        d.castAndResolve(players[0], "Teammates Gain Two")
        d.lives(players) shouldBe listOf(20, 20, 22, 20, 22, 20)
    }

    test("a player count counts teammates, and a teammate who left the game no longer counts") {
        val (d, players) = teamGame()
        d.castAndResolve(players[0], "Count Teammates")
        d.getLifeTotal(players[0]) shouldBe 22

        d.concede(players[2]).error shouldBe null
        d.castAndResolve(players[0], "Count Teammates")
        d.getLifeTotal(players[0]) shouldBe 23
        d.castAndResolve(players[0], "Teammates Gain Two")
        d.getLifeTotal(players[4]) shouldBe 22
    }

    test("an event pattern matches a teammate's event only") {
        val (d, players) = teamGame()
        // The watcher belongs to a teammate of the active player, then to the active player, then to an opponent.
        d.putPermanentOnBattlefield(players[2], "Teammate Life Watcher")
        d.castAndResolve(players[0], "Gain Three")
        d.lives(players) shouldBe listOf(23, 19, 20, 19, 20, 19)

        val (own, ownPlayers) = teamGame()
        own.putPermanentOnBattlefield(ownPlayers[0], "Teammate Life Watcher")
        own.putPermanentOnBattlefield(ownPlayers[1], "Teammate Life Watcher")
        own.castAndResolve(ownPlayers[0], "Gain Three")
        own.lives(ownPlayers) shouldBe listOf(23, 20, 20, 20, 20, 20)
    }

    test("a step trigger fires on a teammate's step, not on yours or an opponent's") {
        val (d, players) = teamGame()
        d.putPermanentOnBattlefield(players[2], "Teammate Upkeep Watcher")
        // Seats are drawn at random, so walk one whole round of turns and key each upkeep by its player.
        repeat(6) {
            val before = d.getLifeTotal(players[2])
            d.passPriorityUntil(Step.END)
            d.passPriorityUntil(Step.UPKEEP)
            d.resolveStack()
            val gained = d.getLifeTotal(players[2]) - before
            gained shouldBe if (d.activePlayer in listOf(players[0], players[4])) 1 else 0
        }
        d.getLifeTotal(players[2]) shouldBe 22
    }

    test("outside team play it names nobody") {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + extra)
            initMirrorMatch(deck = Deck.of("Swamp" to 40))
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val you = d.activePlayer!!
        listOf("Teammates Lose One", "Teammates Gain Two", "Count Teammates").forEach { d.castAndResolve(you, it) }
        d.getLifeTotal(you) shouldBe 20
        d.getLifeTotal(d.getOpponent(you)) shouldBe 20
    }
})

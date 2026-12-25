package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CoinFlipEvent
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.engine.view.ClientEvent
import com.wingedsheep.engine.view.ClientEventTransformer
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.GameRng
import com.wingedsheep.sdk.scripting.FlipAdditionalCoins
import com.wingedsheep.sdk.scripting.WinCoinFlips
import com.wingedsheep.sdk.scripting.effects.Effect
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldEndWith
import kotlinx.serialization.json.Json

/** Which flips are won or lost: a flip that only cares about heads or tails is neither (CR 705.2). */
class FlipCoinWinnerTest : FunSpec({

    fun flipSpell(name: String, flip: Effect) = card(name) {
        manaCost = "{0}"
        typeLine = "Sorcery"
        oracleText = name
        spell { effect = flip }
    }

    val calledFlip = flipSpell("Called Flip", Effects.FlipCoin())
    val sideFlip = flipSpell("Side Flip", Effects.FlipCoinHeadsOrTails())
    val twoSides = flipSpell("Two Sides", Effects.FlipTwoCoins())
    val threeSides = flipSpell("Three Sides", Effects.FlipCoins(3))

    /** Life gained per flip, one digit per trigger: 1 for any flip, 10 for a win, 100 for a loss. */
    val watcher = card("Flip Watcher") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        oracleText = "Watches flips."
        listOf(null to 1, true to 10, false to 100).forEach { (won, life) ->
            triggeredAbility {
                trigger = Triggers.you.flipsCoin(won)
                effect = Effects.GainLife(life)
            }
        }
    }
    val alwaysWin = card("Always Win") {
        manaCost = "{0}"
        typeLine = "Enchantment"
        oracleText = "Win flips."
        staticAbility { ability = WinCoinFlips() }
    }
    val thumb = card("Test Thumb") {
        manaCost = "{0}"
        typeLine = "Artifact"
        oracleText = "Flip two, ignore one."
        staticAbility { ability = FlipAdditionalCoins(2) }
    }

    class Outcome(val d: GameTestDriver, val events: List<GameEvent>) {
        val counted = events.filterIsInstance<CoinFlipEvent>().filterNot { it.ignored }
        val gained = d.getLifeTotal(d.player1) - 20
    }

    fun flip(spell: String, vararg permanents: String, seed: Long = 1): Outcome {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(calledFlip, sideFlip, twoSides, threeSides, watcher, alwaysWin, thumb))
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        (permanents.toList() + "Flip Watcher").forEach { d.putPermanentOnBattlefield(d.player1, it) }
        d.replaceState(d.state.copy(rng = GameRng.seeded(seed)))
        val events = mutableListOf<GameEvent>()
        d.castSpell(d.player1, d.putCardInHand(d.player1, spell)).error shouldBe null
        var steps = 0
        while ((d.stackSize > 0 || d.pendingDecision != null) && steps++ < 60) {
            events += if (d.pendingDecision?.prompt?.contains("which result do you keep") == true) {
                d.submitYesNo(d.player1, true).events
            } else if (d.pendingDecision != null) {
                d.autoResolveDecision()
                emptyList()
            } else {
                d.bothPass().events
            }
        }
        return Outcome(d, events)
    }

    test("a called flip is won or lost") {
        (1L..6L).forEach { seed ->
            val result = flip("Called Flip", seed = seed)
            result.gained shouldBe if (result.counted.single().won) 11 else 101
        }
    }

    listOf("Side Flip" to 1, "Two Sides" to 2, "Three Sides" to 3).forEach { (spell, coins) ->
        test("$spell: heads or tails is only a flip, never won or lost") {
            (1L..6L).forEach { seed ->
                val result = flip(spell, seed = seed)
                result.counted.size shouldBe coins
                result.gained shouldBe coins
            }
        }

        test("$spell: an effect that says you win the flip gives it a winner (CR 705.3)") {
            val result = flip(spell, "Always Win")
            result.counted.all { it.heads && it.won } shouldBe true
            result.gained shouldBe coins * 11
        }

        test("$spell: choosing which coin to keep doesn't give the flip a winner") {
            (1L..6L).forEach { seed ->
                withClue("the flips that paused for a choice and the unanimous ones alike") {
                    flip(spell, "Test Thumb", seed = seed).gained shouldBe coins
                }
            }
        }
    }

    test("the client is told the side, and a winner only when there is one") {
        val d = flip("Called Flip").d
        fun shown(event: CoinFlipEvent) =
            ClientEventTransformer.transform(listOf(event), d.player1).single() as ClientEvent.CoinFlipped
        val flip = CoinFlipEvent(d.player1, heads = true, sourceId = d.player1, sourceName = "Coin")

        shown(flip).won shouldBe true
        shown(flip).description shouldEndWith "you won"
        shown(flip.copy(hasWinner = false, heads = false)).won shouldBe null
        shown(flip.copy(hasWinner = false, heads = false)).description shouldBe "You flipped a coin (Coin) — tails"
        shown(flip.copy(ignored = true)).description shouldBe "You flipped a coin (Coin) — heads, ignored"
    }

    test("a flip logged before the side was recorded still loads, and the side is always sent") {
        for (won in listOf(true, false)) {
            val old = """{"type":"coinFlipped","playerId":"p","won":$won,"sourceId":"s","sourceName":"Coin"}"""
            val event = Json.decodeFromString<ClientEvent>(old) as ClientEvent.CoinFlipped
            event.heads shouldBe won
            Json.encodeToString<ClientEvent>(event) shouldContain "\"heads\":$won"
        }
    }
})

package com.wingedsheep.rules.game

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** From drawing opening hands to the first turn. */
class StartingTheGameTest : RulesTest({
    val leyline = enchantment("{4}") { mayBeginGameOnBattlefield() }

    fun Game.mulligans(seat: Seat) = submit(TakeMulligan(seat.id))
    fun Game.keeps(vararg keeping: Seat) = keeping.forEach { submit(KeepHand(it.id)) }

    section("Mulligans") {
        rule("103.5", "each player starts with seven cards", openingHands = true) {
            seats.map { it.hand.size } shouldBe listOf(7, 7)
        }
        rule("103.5", "a new hand of seven, with a card put on the bottom for each mulligan taken", openingHands = true) {
            repeat(2) { mulligans(you) }
            you.hand.size shouldBe 7
            keeps(you)
            val (first, second) = you.hand
            submit(BottomCards(you.id, listOf(first.id, second.id)))
            you.hand.size shouldBe 5
            you.library.takeLast(2).toSet() shouldBe setOf(first, second)
        }
        rule("103.5b", "an optional exile and redraw neither shuffles nor changes the mulligan count", openingHands = true) {
            fun redraw() = submit(TakeMulligan(you.id, exileAndRedraw = true))
            illegal { redraw() }
            mulligans(you)
            val powder = artifact { flags(AbilityFlag.EXILE_HAND_BEFORE_MULLIGAN) }
            val enabler = you.holds(powder)
            illegal { redraw() }
            val bottom = you.hand.first { it != enabler }
            submit(BottomCards(you.id, listOf(bottom.id)))
            val oldHand = you.hand.toList()
            val expected = you.library.take(oldHand.size)
            redraw()
            you.exile.toSet() shouldBe oldHand.toSet()
            you.hand shouldBe expected
            you.library.last() shouldBe bottom
            mulligans(you)
            keeps(you)
            illegal { redraw() }
            submit(BottomCards(you.id, you.hand.take(2).map { it.id }))
            you.hand.size shouldBe 5
            you.exile.toSet() shouldBe oldHand.toSet()
        }
        rule("103.5", "a kept hand is final", openingHands = true) {
            keeps(you)
            illegal { mulligans(you) }
        }
        rule("103.5", "nobody may go below zero cards", openingHands = true) {
            repeat(7) { mulligans(you) }
            illegal { mulligans(you) }
        }
        rule("103.5", "a Commander pod can charge for the first mulligan",
            players = 3, format = Format.Commander(freeMulligans = 0), openingHands = true) {
            mulligans(you)
            keeps(you)
            submit(BottomCards(you.id, listOf(you.hand.first().id)))
            you.hand.size shouldBe 6
        }
        rule("103.5", "each Commander player has their own allowance before paid mulligans",
            format = Format.Commander(freeMulligans = 2), openingHands = true) {
            repeat(3) { mulligans(you) }
            repeat(2) { mulligans(opponent) }
            keeps(you, opponent)
            submit(BottomCards(you.id, listOf(you.hand.first().id)))
            seats.map { it.hand.size } shouldBe listOf(6, 7)
            state.step shouldBe Step.UPKEEP
        }
        rule("103.5", "the cap in Commander counts only paid mulligans",
            format = Format.Commander(freeMulligans = 2), openingHands = true) {
            repeat(9) { mulligans(you) }
            illegal { mulligans(you) }
        }
        rule("103.5", "unlimited free mulligans allow repeated full redraws until the player keeps",
            format = Format.Commander(freeMulligans = Format.UNLIMITED_MULLIGANS), openingHands = true) {
            repeat(20) { mulligans(you) }
            keeps(you, opponent)
            you.hand.size shouldBe 7
            state.step shouldBe Step.UPKEEP
            illegal { mulligans(you) }
        }
        rule("103.5c", "with more than two players the first one is free", players = 3, openingHands = true) {
            mulligans(you)
            keeps(*seats.toTypedArray())
            you.hand.size shouldBe 7
            state.step shouldBe Step.UPKEEP
        }
    }

    section("Opening hands") {
        rule("103.6a", "a card may begin the game on the battlefield", openingHands = true) {
            val card = you.holds(leyline)
            val other = opponent.holds(leyline)
            keeps(you, opponent)
            decision!!.playerId shouldBe you.id
            yes()
            no()
            (card.onBattlefield to other.zone) shouldBe (true to Zone.HAND)
        }
        rule("103.6a", "with counters, and with something to choose or do as it does", openingHands = true) {
            val card = you.holds(permanent("Enchantment") {
                mayBeginGameOnBattlefield(counters = mapOf(CounterType.CHARGE to 2), then = gainLife())
                replacementEffect(EntersWithChoice(ChoiceType.COLOR))
            })
            keeps(you, opponent)
            yes()
            chooseColor(Color.RED)
            Triple(card.onBattlefield, card.counters(CounterType.CHARGE), you.life) shouldBe Triple(true, 2, 21)
        }
        rule("103.6a", "only for a player its condition is true for", openingHands = true) {
            val gemstone = enchantment { mayBeginGameOnBattlefield(onlyIf = Conditions.IsNotYourTurn) }
            val (first, second) = you.holds(gemstone) to opponent.holds(gemstone)
            keeps(you, opponent)
            decision!!.playerId shouldBe opponent.id
            yes()
            (first.zone to second.onBattlefield) shouldBe (Zone.HAND to true)
        }
        rule("103.6b", "a card may be revealed for something later", openingHands = true) {
            val card = you.holds(artifact { revealFromOpeningHand(Effects.CreateDelayedTrigger(step = Step.UPKEEP, effect = gainLife(6))) })
            keeps(you, opponent)
            yes()
            card.zone shouldBe Zone.HAND
            advanceTo(Step.PRECOMBAT_MAIN)
            you.life shouldBe 26
        }
        rule("609.3", "one revealed for something that can't be done does nothing, and the game goes on", openingHands = true) {
            val card = you.holds(artifact { revealFromOpeningHand(Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)) })
            opponent.holds(leyline)
            keeps(you, opponent)
            yes()
            decision!!.playerId shouldBe opponent.id
            no()
            card.zone shouldBe Zone.HAND
            advanceTo(Step.PRECOMBAT_MAIN)
        }
    }

    section("The first turn") {
        rule("103.8a", "whoever plays first skips their first draw", openingHands = true) {
            keeps(you, opponent)
            advanceTo(Step.PRECOMBAT_MAIN)
            you.hand.size shouldBe 7
            advanceTo(Step.PRECOMBAT_MAIN, whose = opponent)
            opponent.hand.size shouldBe 8
        }
        rule("103.8c", "with more than two players nobody does", players = 3, openingHands = true) {
            keeps(*seats.toTypedArray())
            advanceTo(Step.PRECOMBAT_MAIN)
            you.hand.size shouldBe 8
        }
    }
})

package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.FreeKeywordCosts
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * `FreeKeywordCosts(Keyword.ECHO)` — "You may pay {0} rather than pay the echo cost for permanents
 * you control" (Thick-Skinned Goblin). Its ruling is the spec: "When an echo ability of a permanent
 * you control resolves, you may pay {0}, pay its echo cost, or choose not to pay (and then sacrifice
 * that permanent). Any effects that check whether you paid the echo cost are satisfied if you paid
 * {0} this way."
 */
class FreeKeywordCostsTest : FunSpec({

    val waiver = card("Test Echo Waiver") {
        manaCost = "{1}{R}"
        typeLine = "Creature — Goblin"
        power = 2
        toughness = 1
        staticAbility { ability = FreeKeywordCosts(Keyword.ECHO) }
    }
    // Echo {2}{G}, and "when its echo cost is paid, you gain 3 life" — the Shah of Naar Isle shape.
    val echoBeast = card("Test Echo Beast") {
        manaCost = "{2}{G}"
        typeLine = "Creature — Beast"
        power = 4
        toughness = 4
        echo(ManaCost.parse("{2}{G}"))
        triggeredAbility {
            trigger = Triggers.self.keywordCostPaid(Keyword.ECHO)
            effect = Effects.GainLife(3)
        }
    }
    val discardEcho = card("Test Discard Echo") {
        manaCost = "{1}{B}"
        typeLine = "Creature — Imp"
        power = 2
        toughness = 2
        echo(Costs.pay.Discard())
    }
    val freeEcho = card("Test Free Echo") {
        manaCost = "{3}{R}"
        typeLine = "Creature — Giant"
        power = 3
        toughness = 3
        echo(ManaCost.parse("{0}"))
    }
    val mute = card("Test Muting") {
        manaCost = "{U}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.RemoveAllAbilities(t, Duration.Permanent)
        }
    }

    val deck = Deck.of("Forest" to 20, "Mountain" to 20)

    /** A game on my main phase; [setup] puts my permanents in play, then it runs to my next echo prompt. */
    fun echoGame(setup: GameTestDriver.(me: EntityId) -> Unit): Pair<GameTestDriver, EntityId> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(waiver, echoBeast, discardEcho, freeEcho, mute))
        d.initMirrorMatch(deck = deck)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = d.activePlayer!!
        d.setup(me)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.getOpponent(me))
        d.passPriorityUntil(Step.UPKEEP, me)
        while (d.pendingDecision == null && d.stackSize > 0) d.passPriority(d.state.priorityPlayerId!!)
        return d to me
    }

    fun GameTestDriver.resolveRest() {
        var guard = 0
        while (stackSize > 0 && pendingDecision == null && guard++ < 10) passPriority(state.priorityPlayerId!!)
    }

    test("with lands up, the payer may pay the echo cost, {0}, or not pay") {
        val (d, me) = echoGame { me ->
            putPermanentOnBattlefield(me, "Test Echo Waiver")
            putPermanentOnBattlefield(me, "Test Echo Beast")
            repeat(3) { putLandOnBattlefield(me, "Forest") }
        }
        val ask = d.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        ask.playerId shouldBe me
        ask.options shouldBe listOf("Pay {2}{G}", "Pay {0}", "Sacrifice Test Echo Beast")
    }

    test("paying {0} keeps the permanent, spends nothing, and counts as paying the echo cost") {
        val (d, me) = echoGame { me ->
            putPermanentOnBattlefield(me, "Test Echo Waiver")
            putPermanentOnBattlefield(me, "Test Echo Beast")
            repeat(3) { putLandOnBattlefield(me, "Forest") }
        }
        val life = d.getLifeTotal(me)
        val ask = d.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        d.submitDecision(me, OptionChosenResponse(ask.id, ask.options.indexOf("Pay {0}")))
        withClue("picking {0} is paying it — no second confirmation") { d.pendingDecision shouldBe null }
        d.resolveRest()

        (d.findPermanent(me, "Test Echo Beast") != null) shouldBe true
        d.getUntappedLands(me).size shouldBe 3
        withClue("the echo-cost-paid trigger fired") { d.getLifeTotal(me) shouldBe life + 3 }
    }

    test("the printed echo cost can still be paid instead") {
        val (d, me) = echoGame { me ->
            putPermanentOnBattlefield(me, "Test Echo Waiver")
            putPermanentOnBattlefield(me, "Test Echo Beast")
            repeat(3) { putLandOnBattlefield(me, "Forest") }
        }
        val life = d.getLifeTotal(me)
        val ask = d.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        d.submitDecision(me, OptionChosenResponse(ask.id, ask.options.indexOf("Pay {2}{G}")))
        d.submitYesNo(me, true)
        if (d.pendingDecision != null) d.submitManaAutoPayOrDecline(me, true)
        d.resolveRest()

        (d.findPermanent(me, "Test Echo Beast") != null) shouldBe true
        d.getUntappedLands(me).size shouldBe 0
        d.getLifeTotal(me) shouldBe life + 3
    }

    test("declining sacrifices it, and nothing counts as paid") {
        val (d, me) = echoGame { me ->
            putPermanentOnBattlefield(me, "Test Echo Waiver")
            putPermanentOnBattlefield(me, "Test Echo Beast")
        }
        val life = d.getLifeTotal(me)
        val ask = d.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        withClue("no lands: the unaffordable printed cost isn't offered, {0} is") {
            ask.options shouldBe listOf("Pay {0}", "Sacrifice Test Echo Beast")
        }
        d.submitDecision(me, OptionChosenResponse(ask.id, ask.options.size - 1))
        d.resolveRest()

        d.findPermanent(me, "Test Echo Beast") shouldBe null
        d.getLifeTotal(me) shouldBe life
    }

    test("a non-mana echo cost may be paid with {0} instead") {
        val (d, me) = echoGame { me ->
            putPermanentOnBattlefield(me, "Test Echo Waiver")
            putPermanentOnBattlefield(me, "Test Discard Echo")
            putCardInHand(me, "Forest")
        }
        val hand = d.getHand(me).size
        val ask = d.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        ask.options.size shouldBe 3
        d.submitDecision(me, OptionChosenResponse(ask.id, ask.options.indexOf("Pay {0}")))
        d.resolveRest()

        (d.findPermanent(me, "Test Discard Echo") != null) shouldBe true
        d.getHand(me).size shouldBe hand
    }

    test("an echo cost of {0} is offered once, as before") {
        val (d, me) = echoGame { me ->
            putPermanentOnBattlefield(me, "Test Echo Waiver")
            putPermanentOnBattlefield(me, "Test Free Echo")
        }
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe me
    }

    test("an opponent's waiver doesn't apply to my echo costs") {
        val (d, me) = echoGame { me ->
            putPermanentOnBattlefield(getOpponent(me), "Test Echo Waiver")
            putPermanentOnBattlefield(me, "Test Echo Beast")
            repeat(3) { putLandOnBattlefield(me, "Forest") }
        }
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe me
    }

    test("a waiver that has lost all its abilities grants nothing") {
        val (d, me) = echoGame { me ->
            val goblin = putPermanentOnBattlefield(me, "Test Echo Waiver")
            putPermanentOnBattlefield(me, "Test Echo Beast")
            repeat(3) { putLandOnBattlefield(me, "Forest") }
            val spell = putCardInHand(me, "Test Muting")
            giveMana(me, Color.BLUE)
            castSpellWithTargets(me, spell, listOf(ChosenTarget.Permanent(goblin))).error shouldBe null
            resolveRest()
        }
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe me
    }
})

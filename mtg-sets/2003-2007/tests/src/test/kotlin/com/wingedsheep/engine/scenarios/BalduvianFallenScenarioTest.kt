package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ManaSourcesSelectedResponse
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.engine.support.answerForcedPayments
import com.wingedsheep.mtg.sets.definitions.csp.cards.BalduvianFallen
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

class BalduvianFallenScenarioTest : FunSpec({
    fun manaLand(name: String, vararg taps: Effect) = card(name) {
        typeLine = "Land"
        for (tap in taps) activatedAbility {
            cost = Costs.Tap
            effect = tap
            manaAbility = true
            timing = TimingRule.ManaAbility
        }
    }
    val blueBlack = manaLand("Test Blue-Black Land", Effects.AddMana(Color.BLUE), Effects.AddMana(Color.BLACK))
    val anyColor = manaLand("Test Any-Color Land", Effects.AddAnyColorMana(1))
    val doubleBlack = manaLand("Test Double-Black Land", Effects.AddMana(Color.BLACK, 2))
    val blackRedFilter = card("Test Black-Red Filter") {
        typeLine = "Land"
        activatedAbility {
            cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
            effect = Effects.AddMana(Color.BLACK) then Effects.AddMana(Color.RED)
            manaAbility = true
            timing = TimingRule.ManaAbility
        }
    }
    val wastes = manaLand("Test Colorless Land", Effects.AddColorlessMana(1))

    /** My next upkeep, with a Fallen that had [age] counters and [lands] of mine untapped. */
    class Table(age: Int, vararg lands: String, beforeResolving: Table.() -> Unit = {}) {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + listOf(BalduvianFallen, blueBlack, anyColor, doubleBlack, wastes, blackRedFilter))
        }
        val me: EntityId
        val fallen: EntityId
        val lands: List<EntityId>
        init {
            d.initMirrorMatch(Deck.of("Plains" to 40), startingPlayer = 1)
            me = d.player1
            d.passPriorityUntil(Step.PRECOMBAT_MAIN)
            fallen = d.putCreatureOnBattlefield(me, "Balduvian Fallen")
            d.addComponent(fallen, CountersComponent(mapOf(CounterType.AGE to age)))
            this.lands = lands.map { d.putPermanentOnBattlefield(me, it) }
            d.passPriorityUntil(Step.UPKEEP, me)
            beforeResolving()
            resolveStack()
        }

        fun resolveStack() {
            var passes = 0
            while (d.stackSize > 0 && d.pendingDecision == null && passes++ < 20) d.passPriority(d.priorityPlayer!!)
        }

        fun yes(): SelectManaSourcesDecision? {
            d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
            d.submitYesNo(me, true).error shouldBe null
            return d.pendingDecision as? SelectManaSourcesDecision
        }

        fun respond(picked: List<EntityId> = emptyList(), autoPay: Boolean = false, declined: Boolean = false) =
            d.submitDecision(me, ManaSourcesSelectedResponse(d.pendingDecision!!.id, picked, autoPay, declined = declined))

        fun pay(vararg picked: Int) {
            respond(picked.map { lands[it] }).error shouldBe null
            resolveStack()
        }

        fun autoPay() {
            respond(autoPay = true).error shouldBe null
            resolveStack()
        }

        val pool get() = d.state.getEntity(me)!!.get<ManaPoolComponent>() ?: ManaPoolComponent()
        val size get() = d.state.projectedState.let { it.getPower(fallen) to it.getToughness(fallen) }
        val tapped get() = lands.indices.filter { d.state.getEntity(lands[it])!!.has<TappedComponent>() }
    }

    test("four Swamps for the fourth age counter give +4/+0, until end of turn") {
        val t = Table(3, "Swamp", "Swamp", "Swamp", "Swamp")
        t.yes()!!.requiredCost shouldBe "{4}"
        t.pay(0, 1, 2, 3)
        t.size shouldBe (7 to 5)
        t.d.passPriorityUntil(Step.UPKEEP, t.d.player2)
        t.size shouldBe (3 to 5)
    }

    test("the trigger uses the stack, so the pump waits for it") {
        val t = Table(0, "Swamp")
        t.yes()
        t.respond(listOf(t.lands[0])).error shouldBe null
        t.d.stackSize shouldBe 1
        t.size shouldBe (3 to 5)
        t.resolveStack()
        t.size shouldBe (4 to 5)
    }

    test("the payer picks the mana: Swamp and Mountain, or the Islands") {
        val lands = arrayOf("Island", "Swamp", "Island", "Mountain")
        Table(1, *lands).apply {
            val window = yes()!!
            window.availableSources.map { it.entityId } shouldContainExactlyInAnyOrder this.lands
            pay(1, 3)
            size shouldBe (5 to 5)
            tapped shouldBe listOf(1, 3)
        }
        Table(1, *lands).apply { yes(); pay(0, 1); size shouldBe (4 to 5) }
        Table(1, *lands).apply { yes(); pay(0, 2); size shouldBe (3 to 5); tapped shouldBe listOf(0, 2) }
    }

    test("auto-pay suggests and spends black and red first, and taps no more than it needs") {
        val t = Table(1, "Island", "Swamp", "Plains", "Mountain", "Swamp")
        val suggested = t.yes()!!.autoPaySuggestion
        suggested.size shouldBe 2
        suggested.none { it == t.lands[0] || it == t.lands[2] } shouldBe true
        t.autoPay()
        t.size shouldBe (5 to 5)
        t.tapped.size shouldBe 2
    }

    test("auto-pay makes up the rest from other colors") {
        val t = Table(2, "Island", "Swamp", "Plains")
        t.yes()
        t.autoPay()
        t.size shouldBe (4 to 5)
    }

    test("a source of several colors makes black, picked by hand or by auto-pay") {
        for (land in listOf("Test Blue-Black Land", "Test Any-Color Land")) {
            Table(0, land).apply { yes(); pay(0); size shouldBe (4 to 5) }
            Table(0, land).apply { yes(); autoPay(); size shouldBe (4 to 5) }
        }
    }

    test("a blue-black land tapped for blue inside the window counts for nothing") {
        val t = Table(0, "Test Blue-Black Land")
        t.yes()
        val blue = blueBlack.activatedAbilities.first()
        t.d.submit(ActivateAbility(t.me, t.lands[0], blue.id)).error shouldBe null
        t.pool.blue shouldBe 1
        t.pay()
        t.size shouldBe (3 to 5)
        t.pool.blue shouldBe 0
    }

    test("floating red mana counts, and is spent before floating mana of other colors") {
        val t = Table(1, "Island") {
            d.giveMana(me, Color.GREEN, 2)
            d.giveMana(me, Color.RED, 1)
        }
        t.yes()
        t.pay()
        t.size shouldBe (4 to 5)
        t.pool.green shouldBe 1
        t.pool.red shouldBe 0
        t.tapped shouldBe emptyList()
    }

    test("a land that needs {1} for its black and red mana can't be picked to pay with it for free") {
        val t = Table(1, "Test Black-Red Filter", "Island", "Island")
        t.yes()!!.availableSources.map { it.entityId } shouldContainExactlyInAnyOrder t.lands.drop(1)
        t.respond(listOf(t.lands[0])).error shouldNotBe null
        t.tapped shouldBe emptyList()
        t.autoPay()
        t.size shouldBe (5 to 5)
        t.tapped.size shouldBe 2
    }

    test("after tapping a land by hand, the suggestion still prefers black and red") {
        val t = Table(1, "Test Blue-Black Land", "Island", "Swamp")
        t.yes()
        val black = blueBlack.activatedAbilities.last()
        t.d.submit(ActivateAbility(t.me, t.lands[0], black.id)).error shouldBe null
        (t.d.pendingDecision as SelectManaSourcesDecision).autoPaySuggestion shouldBe listOf(t.lands[2])
    }

    test("floating mana of other colors is enough for auto-pay") {
        val t = Table(1, "Swamp") { d.giveMana(me, Color.GREEN, 2) }
        val window = t.yes()!!
        window.autoPaySuggestion shouldBe emptyList()
        window.autoPayable shouldBe true
        t.autoPay()
        t.size shouldBe (3 to 5)
        t.tapped shouldBe emptyList()
    }

    test("a picked Swamp pays even when floating blue could") {
        val t = Table(0, "Swamp") { d.giveMana(me, Color.BLUE, 1) }
        t.yes()
        t.pay(0)
        t.size shouldBe (4 to 5)
        t.pool.blue shouldBe 1
    }

    test("floating red that pays everything asks nothing more") {
        val t = Table(1, "Swamp") { d.giveMana(me, Color.RED, 2) }
        t.yes() shouldBe null
        t.resolveStack()
        t.size shouldBe (5 to 5)
        t.tapped shouldBe emptyList()
    }

    test("only the mana actually spent counts, not what a two-mana land leaves floating") {
        for (auto in listOf(true, false)) {
            val t = Table(0, "Test Double-Black Land")
            t.yes()
            if (auto) t.autoPay() else t.pay(0)
            t.size shouldBe (4 to 5)
            t.pool.black shouldBe 1
        }
    }

    test("mana that can't pay generic costs stays in the pool") {
        for (auto in listOf(true, false)) {
            val t = Table(0, "Island") {
                d.giveRestrictedMana(me, Color.BLACK, 1, ManaRestriction.CannotPayGenericCosts)
            }
            t.yes()
            if (auto) t.autoPay() else t.pay(0)
            t.size shouldBe (3 to 5)
            t.pool.restrictedMana.size shouldBe 1
        }
    }

    test("colorless mana alone keeps it, with a +0/+0 trigger") {
        val t = Table(1, "Test Colorless Land", "Test Colorless Land")
        t.yes()
        t.respond(t.lands).error shouldBe null
        t.d.stackSize shouldBe 1
        t.resolveStack()
        t.size shouldBe (3 to 5)
        t.d.state.getBattlefield() shouldContain t.fallen
    }

    test("too few picked sources are refused and the question stands") {
        val t = Table(1, "Swamp", "Swamp")
        t.yes()
        t.respond(listOf(t.lands[0])).error shouldNotBe null
        t.tapped shouldBe emptyList()
        t.pay(0, 1)
        t.size shouldBe (5 to 5)
    }

    test("not paying, at either question or for lack of mana, sacrifices it without a trigger") {
        Table(0, "Swamp").apply {
            d.submitYesNo(me, false).error shouldBe null
            d.getGraveyard(me) shouldContain fallen
            d.stackSize shouldBe 0
        }
        Table(0, "Swamp").apply {
            yes()
            respond(declined = true).error shouldBe null
            d.getGraveyard(me) shouldContain fallen
            tapped shouldBe emptyList()
        }
        Table(1, "Swamp").apply {
            d.answerForcedPayments()
            d.pendingDecision shouldBe null
            d.getGraveyard(me) shouldContain fallen
        }
    }
})

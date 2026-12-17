package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.OrderObjectsDecision
import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantReplacementEffect
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * An optional zone-change replacement — `RedirectZoneChange(optional = true)`, "If this permanent
 * would be put into a graveyard, you may put it on top of its owner's library instead" (Pulmonic
 * Sliver grants it to every Sliver). The controller of the permanent that has it answers as the
 * event would happen, whatever moved the permanent — a spell, a sacrifice cost, a state-based
 * action — so the action processor rewinds the action, asks, and replays it with the answer.
 */
class OptionalZoneChangeReplacementTest : FunSpec({
    val lift = RedirectZoneChange(
        newDestination = Zone.LIBRARY,
        appliesTo = EventPattern.ZoneChangeEvent(from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD),
        selfOnly = true,
        optional = true,
    )
    val lifter = card("Test Lifting Sliver") {
        manaCost = "{3}{W}"
        typeLine = "Creature — Sliver"
        power = 3
        toughness = 3
        staticAbility { ability = GrantReplacementEffect(lift, GroupFilter(GameObjectFilter.Permanent.withSubtype("Sliver"))) }
    }
    val drone = card("Test Drone Sliver") {
        manaCost = "{1}"
        typeLine = "Creature — Sliver"
        power = 1
        toughness = 1
    }
    val martyr = card("Test Martyr Sliver") {
        manaCost = "{1}"
        typeLine = "Creature — Sliver"
        power = 1
        toughness = 1
        activatedAbility {
            cost = Costs.SacrificeSelf
            effect = Effects.GainLife(1)
        }
    }
    val ruin = card("Ruin Creature") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.Move(creature, Zone.GRAVEYARD, byDestruction = true)
        }
    }
    val sweep = card("Sweep Creatures") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Patterns.Group.destroyAllPipeline(GameObjectFilter.Creature) }
    }
    val sweepEach = card("Sweep Each Creature") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell { effect = Patterns.Group.destroyAll(GroupFilter(GameObjectFilter.Creature)) }
    }
    val zap = card("Zap Creature") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.DealDamage(5, creature)
        }
    }
    val ping = card("Ping Creature") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.DealDamage(1, creature)
        }
    }
    val seize = card("Seize Creature") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.GainControl(creature)
        }
    }
    val anthem = card("Test Anthem Sliver") {
        manaCost = "{2}"
        typeLine = "Creature — Sliver"
        power = 1
        toughness = 1
        staticAbility { ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.withSubtype("Sliver"))) }
    }
    val phoenix = card("Test Returning Bird") {
        manaCost = "{2}"
        typeLine = "Creature — Bird"
        power = 2
        toughness = 2
        replacementEffect(lift)
    }
    val sanctum = card("Test Void Sanctum") {
        manaCost = "{2}"
        typeLine = "Enchantment"
        replacementEffect(RedirectZoneChange(newDestination = Zone.EXILE, appliesTo = EventPattern.ZoneChangeEvent(to = Zone.GRAVEYARD)))
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(lifter, drone, martyr, ruin, sweep, sweepEach, zap, sanctum, ping, seize, anthem, phoenix))
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.cast(p: EntityId, name: String, targets: List<EntityId> = emptyList()) {
        castSpell(p, putCardInHand(p, name), targets = targets).error shouldBe null
    }

    /** Pass priority until something asks a question or the stack is empty. */
    fun GameTestDriver.resolveUntilAsked() {
        var guard = 0
        while (pendingDecision == null && stackSize > 0 && guard++ < 20) bothPass()
    }

    fun GameTestDriver.yesNo(): YesNoDecision = pendingDecision.shouldBeInstanceOf<YesNoDecision>()

    test("asked before anything happens; yes puts the destroyed Sliver on top of its owner's library") {
        val d = driver(); val me = d.activePlayer!!
        d.putCreatureOnBattlefield(me, lifter.name)
        val sliver = d.putCreatureOnBattlefield(me, drone.name)
        d.cast(me, ruin.name, listOf(sliver))
        d.resolveUntilAsked()

        val question = d.yesNo()
        question.playerId shouldBe me
        question.prompt shouldContain "Test Drone Sliver would be put into a graveyard"
        withClue("the action was rewound: the spell hasn't resolved and the Sliver is still in play") {
            d.state.getBattlefield() shouldContain sliver
            d.stackSize shouldBe 1
        }

        d.submitYesNo(me, true).error shouldBe null
        d.state.getLibrary(me).first() shouldBe sliver
        d.getGraveyard(me) shouldNotContain sliver
        d.stackSize shouldBe 0
        d.state.replacementChoices.isEmpty shouldBe true
    }

    test("no lets the Sliver go to the graveyard") {
        val d = driver(); val me = d.activePlayer!!
        d.putCreatureOnBattlefield(me, lifter.name)
        val sliver = d.putCreatureOnBattlefield(me, drone.name)
        d.cast(me, ruin.name, listOf(sliver))
        d.resolveUntilAsked()

        d.submitYesNo(me, false).error shouldBe null
        d.getGraveyard(me) shouldContain sliver
        d.pendingDecision shouldBe null
    }

    test("the Sliver's controller answers, even when an opponent's spell destroys it") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.putCreatureOnBattlefield(opp, lifter.name)
        val sliver = d.putCreatureOnBattlefield(opp, drone.name)
        d.cast(me, ruin.name, listOf(sliver))
        d.resolveUntilAsked()

        d.yesNo().playerId shouldBe opp
        d.submitYesNo(opp, true).error shouldBe null
        d.state.getLibrary(opp).first() shouldBe sliver
    }

    test("lethal damage — a state-based action — asks too") {
        val d = driver(); val me = d.activePlayer!!
        val sliver = d.putCreatureOnBattlefield(me, lifter.name)
        d.cast(me, zap.name, listOf(sliver))
        d.resolveUntilAsked()

        d.yesNo().playerId shouldBe me
        d.submitYesNo(me, true).error shouldBe null
        d.state.getLibrary(me).first() shouldBe sliver
        d.state.getBattlefield() shouldNotContain sliver
    }

    test("a Sliver sacrificed to pay a cost is asked about as the cost is paid") {
        val d = driver(); val me = d.activePlayer!!
        d.putCreatureOnBattlefield(me, lifter.name)
        val sliver = d.putCreatureOnBattlefield(me, martyr.name)
        d.submit(ActivateAbility(me, sliver, martyr.activatedAbilities.first().id)).error shouldBe null

        d.yesNo().playerId shouldBe me
        d.state.getBattlefield() shouldContain sliver
        d.submitYesNo(me, true).error shouldBe null
        d.state.getLibrary(me).first() shouldBe sliver
        withClue("the ability was still activated") { d.stackSize shouldBe 1 }
    }

    test("declining leaves the event to another replacement that applies") {
        val d = driver(); val me = d.activePlayer!!
        d.putCreatureOnBattlefield(me, lifter.name)
        d.putPermanentOnBattlefield(me, sanctum.name)
        val sliver = d.putCreatureOnBattlefield(me, drone.name)
        d.cast(me, ruin.name, listOf(sliver))
        d.resolveUntilAsked()

        withClue("no names where the Sliver really goes") { d.yesNo().noText shouldBe "Exile it" }
        d.submitYesNo(me, false).error shouldBe null
        d.state.getExile(me) shouldContain sliver
    }

    for ((label, spell) in listOf("a destroy-all pipeline" to sweep, "a destroy-each loop" to sweepEach)) {
        test("$label: the granter dying alongside still lifts the others, and the owner orders them ($label)") {
            val d = driver(); val me = d.activePlayer!!
            val granter = d.putCreatureOnBattlefield(me, lifter.name)
            val other = d.putCreatureOnBattlefield(me, drone.name)
            d.cast(me, spell.name)
            d.resolveUntilAsked()

            val asked = mutableListOf<EntityId>()
            var guard = 0
            while (d.pendingDecision is YesNoDecision && guard++ < 5) {
                asked += d.yesNo().context.subjectEntityId!!
                d.submitYesNo(me, true).error shouldBe null
            }
            withClue("both Slivers were asked about") { asked.toSet() shouldBe setOf(granter, other) }

            val order = d.pendingDecision.shouldBeInstanceOf<OrderObjectsDecision>()
            order.playerId shouldBe me
            order.objects.toSet() shouldBe setOf(granter, other)
            d.submitDecision(me, OrderedResponse(order.id, listOf(other, granter))).error shouldBe null

            d.state.getLibrary(me).take(2) shouldBe listOf(other, granter)
            d.getGraveyard(me) shouldNotContain granter
            d.getGraveyard(me) shouldNotContain other
        }
    }

    test("the owner's order is honoured either way round") {
        val d = driver(); val me = d.activePlayer!!
        val granter = d.putCreatureOnBattlefield(me, lifter.name)
        val other = d.putCreatureOnBattlefield(me, drone.name)
        d.cast(me, sweep.name)
        d.resolveUntilAsked()
        while (d.pendingDecision is YesNoDecision) d.submitYesNo(me, true).error shouldBe null
        d.submitDecision(me, OrderedResponse(d.pendingDecision!!.id, listOf(granter, other))).error shouldBe null

        d.state.getLibrary(me).take(2) shouldBe listOf(granter, other)
    }

    test("one yes and one no: only the accepted Sliver is lifted, with no order to choose") {
        val d = driver(); val me = d.activePlayer!!
        val granter = d.putCreatureOnBattlefield(me, lifter.name)
        val other = d.putCreatureOnBattlefield(me, drone.name)
        d.cast(me, sweep.name)
        d.resolveUntilAsked()
        var guard = 0
        while (d.pendingDecision is YesNoDecision && guard++ < 5) {
            val about = d.yesNo().context.subjectEntityId
            d.submitYesNo(me, about == other).error shouldBe null
        }

        d.pendingDecision shouldBe null
        d.state.getLibrary(me).first() shouldBe other
        d.getGraveyard(me) shouldContain granter
    }

    test("a card's own printed optional replacement asks too") {
        val d = driver(); val me = d.activePlayer!!
        val bird = d.putCreatureOnBattlefield(me, phoenix.name)
        d.cast(me, ruin.name, listOf(bird))
        d.resolveUntilAsked()

        d.yesNo().context.subjectEntityId shouldBe bird
        d.submitYesNo(me, true).error shouldBe null
        d.state.getLibrary(me).first() shouldBe bird
    }

    test("arrivals from separate events of one action aren't ordered: the later one lands on top") {
        val d = driver(); val me = d.activePlayer!!
        d.putCreatureOnBattlefield(me, lifter.name)
        val lord = d.putCreatureOnBattlefield(me, anthem.name)
        val hurt = d.putCreatureOnBattlefield(me, drone.name)
        d.cast(me, ping.name, listOf(hurt))
        d.resolveUntilAsked()
        withClue("the anthem keeps the damaged Sliver alive") { d.state.getBattlefield() shouldContain hurt }

        // Destroying the anthem is one event; the damaged Sliver then dies to a state-based action.
        d.cast(me, ruin.name, listOf(lord))
        d.resolveUntilAsked()
        var guard = 0
        while (d.pendingDecision is YesNoDecision && guard++ < 5) d.submitYesNo(me, true).error shouldBe null

        d.pendingDecision shouldBe null
        d.state.getLibrary(me).take(2) shouldBe listOf(hurt, lord)
    }

    test("a stolen Sliver: its controller answers, and it goes on top of its owner's library") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.putCreatureOnBattlefield(me, lifter.name)
        val theirs = d.putCreatureOnBattlefield(opp, drone.name)
        d.cast(me, seize.name, listOf(theirs))
        d.resolveUntilAsked()
        d.state.projectedState.getController(theirs) shouldBe me

        d.cast(me, ruin.name, listOf(theirs))
        d.resolveUntilAsked()
        d.yesNo().playerId shouldBe me
        d.submitYesNo(me, true).error shouldBe null
        d.state.getLibrary(opp).first() shouldBe theirs
        d.state.getLibrary(me) shouldNotContain theirs
    }

    for (turn in listOf("the first player's turn", "the second player's turn")) {
        test("simultaneous questions to both players come in APNAP order ($turn)") {
            val d = driver()
            if (turn == "the second player's turn") {
                d.passPriorityUntil(Step.PRECOMBAT_MAIN, activePlayer = d.getOpponent(d.activePlayer!!))
            }
            val ap = d.activePlayer!!; val nap = d.getOpponent(ap)
            // One of the two turns moves the non-active player's Sliver first, whatever the
            // battlefield's iteration order.
            val napSliver = d.putCreatureOnBattlefield(nap, lifter.name)
            val apSliver = d.putCreatureOnBattlefield(ap, drone.name)
            d.cast(ap, sweep.name)
            d.resolveUntilAsked()

            d.yesNo().playerId shouldBe ap
            d.yesNo().context.subjectEntityId shouldBe apSliver
            d.submitYesNo(ap, true).error shouldBe null
            d.yesNo().playerId shouldBe nap
            d.yesNo().context.subjectEntityId shouldBe napSliver
            d.submitYesNo(nap, true).error shouldBe null
            d.state.getLibrary(ap).first() shouldBe apSliver
            d.state.getLibrary(nap).first() shouldBe napSliver
        }
    }

    test("a permanent that isn't a Sliver is never asked about") {
        val d = driver(); val me = d.activePlayer!!
        d.putCreatureOnBattlefield(me, lifter.name)
        val bears = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        d.cast(me, ruin.name, listOf(bears))
        d.resolveUntilAsked()

        d.pendingDecision shouldBe null
        d.getGraveyard(me) shouldContain bears
    }
})

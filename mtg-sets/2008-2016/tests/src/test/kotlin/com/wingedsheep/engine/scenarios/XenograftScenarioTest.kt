package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.CountersAddedEvent
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ktk.cards.ChiefOfTheEdge
import com.wingedsheep.mtg.sets.definitions.m10.cards.RuneclawBear
import com.wingedsheep.mtg.sets.definitions.m12.cards.TurnToFrog
import com.wingedsheep.mtg.sets.definitions.m21.cards.ConclaveMentor
import com.wingedsheep.mtg.sets.definitions.mor.cards.BramblewoodParagon
import com.wingedsheep.mtg.sets.definitions.mrd.cards.RaiseTheAlarm
import com.wingedsheep.mtg.sets.definitions.nph.cards.Xenograft
import com.wingedsheep.mtg.sets.definitions.ody.cards.Zombify
import com.wingedsheep.mtg.sets.definitions.scg.cards.TitanicBulvox
import com.wingedsheep.mtg.sets.definitions.spm.cards.SpiderPunk
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.sdk.scripting.Duration
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Xenograft (NPH #51): each creature you control is the chosen type — including, as an entrant is
 * judged by other permanents' enters-with replacements (CR 614.12), one that is still entering.
 */
class XenograftScenarioTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(
            TestCards.all + listOf(
                Xenograft, BramblewoodParagon, RuneclawBear, TurnToFrog, ConclaveMentor, RaiseTheAlarm, Zombify,
                TitanicBulvox, SpiderPunk, ChiefOfTheEdge
            )
        )
        initMirrorMatch(deck = Deck.of("Forest" to 40), skipMulligans = true)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.cast(
        player: EntityId, name: String, targets: List<ChosenTarget> = emptyList(), faceDown: Boolean = false
    ): EntityId {
        val id = putCardInHand(player, name)
        Color.entries.forEach { giveMana(player, it, 2) }
        giveColorlessMana(player, 6)
        submit(
            CastSpell(player, id, targets, castFaceDown = faceDown, paymentStrategy = PaymentStrategy.FromPool)
        ).error shouldBe null
        return id
    }

    fun GameTestDriver.xenograft(player: EntityId, type: String): EntityId {
        val id = cast(player, "Xenograft")
        bothPass()
        val decision = pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        submitDecision(player, OptionChosenResponse(decision.id, decision.options.indexOf(type))).error shouldBe null
        return id
    }

    fun GameTestDriver.counters(id: EntityId) =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    test("only creatures you control on the battlefield are the chosen type, beside their own") {
        val d = driver()
        val me = d.activePlayer!!
        val mine = d.putCreatureOnBattlefield(me, "Runeclaw Bear")
        val theirs = d.putCreatureOnBattlefield(d.getOpponent(me), "Runeclaw Bear")
        val graveyard = d.putCardInGraveyard(me, "Runeclaw Bear")
        val xenograft = d.xenograft(me, "Warrior")

        d.state.projectedState.getSubtypes(mine) shouldBe setOf("Bear", "Warrior")
        d.state.projectedState.getSubtypes(theirs) shouldBe setOf("Bear")
        d.state.projectedState.hasSubtype(graveyard, "Warrior") shouldBe false

        d.moveToGraveyard(xenograft)
        d.state.projectedState.getSubtypes(mine) shouldBe setOf("Bear")
    }

    test("a cast, reanimated or created creature is a Warrior to Bramblewood Paragon as it enters") {
        val d = driver()
        val me = d.activePlayer!!
        d.putCreatureOnBattlefield(me, "Bramblewood Paragon")
        val before = d.cast(me, "Runeclaw Bear").also { d.bothPass() }
        val xenograft = d.xenograft(me, "Warrior")

        d.counters(before) shouldBe 0
        val cast = d.cast(me, "Runeclaw Bear").also { d.bothPass() }
        d.counters(cast) shouldBe 1

        val dead = d.putCardInGraveyard(me, "Runeclaw Bear")
        d.cast(me, "Zombify", listOf(ChosenTarget.Card(dead, me, Zone.GRAVEYARD)))
        d.bothPass()
        d.counters(dead) shouldBe 1

        d.cast(me, "Raise the Alarm")
        d.bothPass()
        val tokens = d.getCreatures(me).filter { d.state.getEntity(it)?.has<TokenComponent>() == true }
        tokens.map { d.counters(it) } shouldBe listOf(1, 1)

        d.moveToGraveyard(xenograft)
        val after = d.cast(me, "Runeclaw Bear").also { d.bothPass() }
        d.counters(after) shouldBe 0
    }

    test("an opponent's creature isn't the chosen type as it enters") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        d.putCreatureOnBattlefield(opponent, "Bramblewood Paragon")
        d.xenograft(me, "Warrior")
        val bear = d.cast(me, "Runeclaw Bear").also { d.bothPass() }
        d.counters(bear) shouldBe 0
    }

    test("a creature's own broad counter modifier doesn't apply to its own entry") {
        val d = driver()
        val me = d.activePlayer!!
        d.putCreatureOnBattlefield(me, "Bramblewood Paragon")
        d.xenograft(me, "Warrior")
        val mentor = d.cast(me, "Conclave Mentor").also { d.bothPass() }
        d.counters(mentor) shouldBe 1
        val bear = d.cast(me, "Runeclaw Bear").also { d.bothPass() }
        d.counters(bear) shouldBe 2
    }

    test("a creature cast face down gets the counter without its name leaking") {
        val d = driver()
        val me = d.activePlayer!!
        d.putCreatureOnBattlefield(me, "Bramblewood Paragon")
        d.xenograft(me, "Warrior")
        val morph = d.cast(me, "Titanic Bulvox", faceDown = true)
        d.bothPass()
        d.counters(morph) shouldBe 1
        d.state.projectedState.getSubtypes(morph) shouldBe setOf("Warrior")
        d.events.filterIsInstance<CountersAddedEvent>().last().entityName shouldBe "Face-down creature"
        // Paragon's trample reaches it through the counter.
        d.state.projectedState.hasKeyword(morph, Keyword.TRAMPLE) shouldBe true
    }

    test("a face-down creature is the chosen type to a lord, but a creature spell isn't") {
        val d = driver()
        val me = d.activePlayer!!
        d.putCreatureOnBattlefield(me, "Chief of the Edge")
        d.xenograft(me, "Warrior")
        val morph = d.cast(me, "Titanic Bulvox", faceDown = true)
        d.bothPass()
        // Chief of the Edge: other Warrior creatures you control get +1/+0.
        d.state.projectedState.getPower(morph) shouldBe 3
        d.state.projectedState.getToughness(morph) shouldBe 2

        val spell = d.cast(me, "Runeclaw Bear")
        d.state.projectedState.hasSubtype(spell, "Warrior") shouldBe false
        d.bothPass()
        d.state.projectedState.hasSubtype(spell, "Warrior") shouldBe true
    }

    test("a creature that will be a Spider is asked for Spider-Punk's granted riot") {
        val d = driver()
        val me = d.activePlayer!!
        d.putCreatureOnBattlefield(me, "Spider-Punk")
        d.xenograft(me, "Spider")
        val bear = d.cast(me, "Runeclaw Bear").also { d.bothPass() }
        val riot = d.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        d.submitDecision(me, OptionChosenResponse(riot.id, 0)).error shouldBe null
        d.counters(bear) shouldBe 1
    }

    test("a later type-setting effect overwrites the chosen type; a later Xenograft adds to it") {
        val d = driver()
        val me = d.activePlayer!!
        val bear = d.putCreatureOnBattlefield(me, "Runeclaw Bear")
        d.xenograft(me, "Warrior")
        d.cast(me, "Turn to Frog", listOf(ChosenTarget.Permanent(bear)))
        d.bothPass()
        d.state.projectedState.getSubtypes(bear) shouldBe setOf("Frog")
        d.xenograft(me, "Elf")
        d.state.projectedState.getSubtypes(bear) shouldBe setOf("Frog", "Elf")
    }

    test("an opponent's animation doesn't make Xenograft wait past a later Turn to Frog") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val bear = d.putCreatureOnBattlefield(me, "Runeclaw Bear")
        d.xenograft(me, "Warrior")
        d.cast(me, "Turn to Frog", listOf(ChosenTarget.Permanent(bear)))
        d.bothPass()
        // Opponent's land becomes a creature after the Frog: not one Xenograft could ever reach.
        val land = d.putLandOnBattlefield(opponent, "Island")
        d.replaceState(d.state.addFloatingEffect(
            layer = Layer.TYPE,
            modification = SerializableModification.AddType("CREATURE"),
            affectedEntities = setOf(land),
            duration = Duration.EndOfTurn,
            context = EffectContext(sourceId = null, controllerId = opponent),
            timestamp = d.state.timestamp + 100
        ))
        d.state.projectedState.isCreature(land) shouldBe true
        d.state.projectedState.getSubtypes(bear) shouldBe setOf("Frog")
    }
})

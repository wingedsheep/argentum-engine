package com.wingedsheep.engine.mechanics.layers

import com.wingedsheep.engine.state.Component
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent
import com.wingedsheep.engine.state.components.battlefield.ReceivedCountersThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.battlefield.TimestampComponent
import com.wingedsheep.engine.state.components.combat.DamageAssignmentComponent
import com.wingedsheep.engine.state.components.combat.FirstStrikeStepAssignerComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CreatureStats
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.conditions.IsYourTurn
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * [ProjectionReuse] carries a projection over exactly while it still holds. The test build also
 * checks each reuse in the whole suite against a fresh projection; here it is about which changes
 * lead to one.
 */
class ProjectionReuseTest : FunSpec({
    val you = EntityId.of("you")
    val opponent = EntityId.of("opponent")
    val bear = EntityId.of("bear")
    val lord = EntityId.of("lord")

    fun creature(name: String) = CardComponent(
        cardDefinitionId = name, name = name, manaCost = ManaCost(emptyList()),
        typeLine = TypeLine(cardTypes = setOf(CardType.CREATURE)), ownerId = you, baseStats = CreatureStats(2, 2),
    )

    fun permanent(name: String, vararg more: Component) =
        ComponentContainer.of(creature(name), ControllerComponent(you), TimestampComponent(1), *more)

    /** You control a Bear and a Lord whose static gives [affects] +1/+1 while [condition] holds. */
    fun board(affects: AffectsFilter = AffectsFilter.OtherCreaturesYouControl, condition: Condition? = null): GameState =
        GameState(turnOrder = listOf(you, opponent), activePlayerId = you)
            .withEntity(you, ComponentContainer.EMPTY)
            .withEntity(opponent, ComponentContainer.EMPTY)
            .withEntity(bear, permanent("Bear"))
            .withEntity(
                lord,
                permanent("Lord", ContinuousEffectSourceComponent(listOf(
                    ContinuousEffectData(
                        modification = Modification.ModifyPowerToughness(1, 1),
                        affectsFilter = affects,
                        sourceCondition = condition,
                    )
                ))),
            )
            .let { it.copy(zones = mapOf(ZoneKey(you, Zone.BATTLEFIELD) to listOf(bear, lord))) }

    fun GameState.sharesProjectionWith(other: GameState): Boolean =
        projectedState.getAllProjectedValues() === other.projectedState.getAllProjectedValues()

    fun GameState.bearPower(): Int? = projectedState.getPower(bear)

    test("a projection answers whether any permanent has a type or keyword") {
        val projected = board().projectedState
        projected.anyHasType("CREATURE") shouldBe true
        projected.anyHasType("PLANESWALKER") shouldBe false
        projected.anyHasKeyword(Keyword.FLYING) shouldBe false
        val flier = creature("Bear").copy(baseKeywords = setOf(Keyword.FLYING))
        board().updateEntity(bear) { it.with(flier) }.projectedState.anyHasKeyword(Keyword.FLYING) shouldBe true
    }

    test("bookkeeping on permanents and players, priority and the stack keep the projection") {
        val before = board()
        before.bearPower() shouldBe 3

        val after = before
            .updateEntity(bear) { it.with(TappedComponent).with(DamageComponent(1)) }
            .updateEntity(you) { it.with(DamageComponent(1)) }
            .withEntity(EntityId.of("ability"), ComponentContainer.EMPTY)
            .copy(priorityPlayerId = opponent, stack = listOf(EntityId.of("ability")))

        after.sharesProjectionWith(before) shouldBe true
        after.updateEntity(bear) { it.without<TappedComponent>() }.sharesProjectionWith(before) shouldBe true
    }

    test("combat damage bookkeeping, counter history and entry times keep the projection") {
        val before = board()
        before.bearPower() shouldBe 3
        before.updateEntity(bear) {
            it.with(FirstStrikeStepAssignerComponent)
                .with(DamageAssignmentComponent(mapOf(opponent to 3)))
                .with(ReceivedCountersThisTurnComponent())
                .with(RevealedToComponent.to(opponent))
                .with(BattlefieldEntryTimestampComponent(9))
        }.sharesProjectionWith(before) shouldBe true
    }

    test("counters, control and leaving the battlefield end it") {
        val before = board()
        before.bearPower() shouldBe 3

        before.updateEntity(bear) { it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 1))) }
            .bearPower() shouldBe 4
        before.updateEntity(bear) { it.with(ControllerComponent(opponent)) }.bearPower() shouldBe 2
        before.copy(zones = mapOf(ZoneKey(you, Zone.BATTLEFIELD) to listOf(bear))).bearPower() shouldBe 2
    }

    test("a permanent phasing out or in ends it, and the battlefield is always the state's own") {
        val before = board()
        before.bearPower() shouldBe 3
        before.updateEntity(bear) { it.with(TappedComponent) }
            .also { it.bearPower() shouldBe 3 }.getBattlefield() shouldBe listOf(bear, lord)

        val out = before.updateEntity(lord) { it.with(PhasedOutComponent(you)) }
        out.bearPower() shouldBe 2
        out.getBattlefield() shouldBe listOf(bear)
        val backIn = out.updateEntity(lord) { it.without<PhasedOutComponent>() }
        backIn.bearPower() shouldBe 3
        backIn.getBattlefield() shouldBe listOf(bear, lord)
    }

    test("a change to every entity at once keeps it when only bookkeeping changed") {
        val before = board().updateEntity(bear) { it.with(TappedComponent) }
        before.bearPower() shouldBe 3
        before.updateEntities { _, container -> container.without<TappedComponent>() }
            .sharesProjectionWith(before) shouldBe true
    }

    test("a floating effect starting or ending ends it") {
        val before = board()
        before.bearPower() shouldBe 3
        val pumped = before.copy(floatingEffects = listOf(
            ActiveFloatingEffect(
                id = EntityId.of("pump"),
                effect = FloatingEffectData(
                    layer = Layer.POWER_TOUGHNESS,
                    sublayer = Sublayer.MODIFICATIONS,
                    modification = SerializableModification.ModifyPowerToughness(3, 3),
                    affectedEntities = setOf(bear),
                ),
                duration = Duration.EndOfTurn,
                sourceId = null,
                controllerId = you,
                timestamp = 2,
            )
        ))
        pumped.bearPower() shouldBe 6
        val tapped = pumped.updateEntity(bear) { it.with(TappedComponent) }
        tapped.sharesProjectionWith(pumped) shouldBe true
        tapped.copy(floatingEffects = emptyList()).bearPower() shouldBe 3
    }

    test("an effect on tapped creatures sees one tap") {
        val before = board(AffectsFilter.Generic(GroupFilter(GameObjectFilter.Creature.tapped())))
        before.bearPower() shouldBe 2
        before.updateEntity(bear) { it.with(TappedComponent) }.bearPower() shouldBe 3
    }

    test("an effect for your turn keeps the projection within it and loses it with the turn") {
        val before = board(condition = IsYourTurn)
        before.bearPower() shouldBe 3
        before.updateEntity(bear) { it.with(TappedComponent) }.sharesProjectionWith(before) shouldBe true
        before.copy(activePlayerId = opponent).bearPower() shouldBe 2
    }

    test("a condition on another zone sees a card arrive there") {
        val before = board(condition = Exists(Player.You, Zone.GRAVEYARD))
        before.bearPower() shouldBe 2
        val card = EntityId.of("card")
        before.withEntity(card, ComponentContainer.of(creature("Dead Bear")))
            .let { it.copy(zones = it.zones + (ZoneKey(you, Zone.GRAVEYARD) to listOf(card))) }
            .bearPower() shouldBe 3
    }
})

package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.core.LibraryShuffledEvent
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ExiledFromZoneComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class TrackedMoveTest : FunSpec({
    val registry = CardRegistry()
    val zones = ZoneTransitionService(registry, predicateEvaluator = PredicateEvaluator(cardRegistry = null))
    val executor = MoveCollectionExecutor(zones, registry)
    val player = EntityId.generate()
    val source = EntityId.generate()
    val card = EntityId.generate()
    val land = CardComponent(
        cardDefinitionId = "Land", name = "Land", manaCost = ManaCost(emptyList()),
        typeLine = TypeLine(cardTypes = setOf(CardType.LAND)), ownerId = player
    )
    val state = GameState(turnOrder = listOf(player))
        .withEntity(player, ComponentContainer())
        .withEntity(source, ComponentContainer().with(LinkedExileComponent(listOf(card))))
        .withEntity(card, ComponentContainer().with(land).with(OwnerComponent(player)))
        .addToZone(ZoneKey(player, Zone.EXILE), card)
    val context = EffectContext(
        sourceId = source, controllerId = player,
        pipeline = PipelineState(storedCollections = mapOf("cards" to listOf(card), "previous" to listOf(source)))
    )

    test("an in-place filtered move replaces its candidates with an empty result") {
        val move = MoveCollectionEffect(
            "cards", CardDestination.ToZone(Zone.HAND), filter = GameObjectFilter.Creature, storeMovedAs = "cards"
        )
        val result = executor.execute(state, move, context)
        result.outcome shouldBe Outcome.Done
        result.updatedCollections["cards"] shouldBe emptyList<EntityId>()
        result.state.getZone(ZoneKey(player, Zone.EXILE)) shouldBe listOf(card)
    }

    test("a shuffle still happens when the move clears a previous result") {
        val move = MoveCollectionEffect(
            "cards", CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Shuffled),
            filter = GameObjectFilter.Creature, storeMovedAs = "previous"
        )
        val result = executor.execute(state, move, context)
        result.events.filterIsInstance<LibraryShuffledEvent>().size shouldBe 1
        result.updatedCollections["previous"] shouldBe emptyList<EntityId>()
    }

    test("returning a card exiled from exile records no move") {
        val fromExile = state.updateEntity(card) { it.with(ExiledFromZoneComponent(Zone.EXILE)) }
        val move = MoveCollectionEffect("cards", CardDestination.ToZoneExiledFrom(), storeMovedAs = "previous")
        val result = executor.execute(fromExile, move, context)
        result.events.size shouldBe 0
        result.updatedCollections["previous"] shouldBe emptyList<EntityId>()
    }

    test("unlinking the returned card preserves the move result") {
        val move = MoveCollectionEffect(
            "cards", CardDestination.ToZone(Zone.HAND), unlinkFromSource = true, storeMovedAs = "previous"
        )
        val result = executor.execute(state, move, context)
        result.state.getZone(ZoneKey(player, Zone.HAND)) shouldBe listOf(card)
        result.state.getEntity(source)?.get<LinkedExileComponent>()?.exiledIds shouldBe emptyList<EntityId>()
        result.updatedCollections["previous"] shouldBe listOf(card)
    }
})

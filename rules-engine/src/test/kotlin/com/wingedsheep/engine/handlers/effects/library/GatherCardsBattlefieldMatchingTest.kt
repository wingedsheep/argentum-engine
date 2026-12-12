package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.mechanics.layers.ActiveFloatingEffect
import com.wingedsheep.engine.mechanics.layers.FloatingEffectData
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.GatherCardsEffect
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import com.wingedsheep.engine.core.Outcome

class GatherCardsBattlefieldMatchingTest : FunSpec({

    val executor = GatherCardsExecutor(predicateEvaluator = PredicateEvaluator(cardRegistry = null))

    val playerId = EntityId.generate()
    val opponentId = EntityId.generate()
    val creatureId1 = EntityId.generate()
    val creatureId2 = EntityId.generate()
    val creatureId3 = EntityId.generate()
    val enchantmentId = EntityId.generate()

    fun cardComponent(
        name: String,
        ownerId: EntityId,
        cardTypes: Set<CardType> = setOf(CardType.CREATURE),
        subtypes: Set<Subtype> = emptySet()
    ) = CardComponent(
        cardDefinitionId = name,
        name = name,
        manaCost = ManaCost(emptyList()),
        typeLine = TypeLine(cardTypes = cardTypes, subtypes = subtypes),
        ownerId = ownerId
    )

    fun battlefieldState(
        vararg permanents: Triple<EntityId, EntityId, CardComponent>
    ): GameState {
        var state = GameState()
            .withEntity(playerId, ComponentContainer())
            .withEntity(opponentId, ComponentContainer())

        for ((cardId, controllerId, cardComp) in permanents) {
            val container = ComponentContainer()
                .with(cardComp)
                .with(OwnerComponent(cardComp.ownerId!!))
                .with(ControllerComponent(controllerId))
            state = state.withEntity(cardId, container)
            state = state.addToZone(ZoneKey(controllerId, Zone.BATTLEFIELD), cardId)
        }
        return state
    }

    fun context(controllerId: EntityId) = EffectContext(
        sourceId = null,
        controllerId = controllerId,
    )

    fun gatherEffect(
        filter: GameObjectFilter = GameObjectFilter.Any,
        player: Player = Player.Each
    ) = GatherCardsEffect(
        source = CardSource.BattlefieldMatching(filter = filter, player = player),
        storeAs = "gathered"
    )

    test("pipeline and return pattern exclude the first target while excludeChosenTargets spares both") {
        val state = battlefieldState(
            Triple(creatureId1, playerId, cardComponent("Bear", playerId)),
            Triple(creatureId2, playerId, cardComponent("Wolf", playerId)),
            Triple(creatureId3, playerId, cardComponent("Fox", playerId))
        )
        val ctx = context(playerId).copy(targets = listOf(
            ChosenTarget.Permanent(creatureId1), ChosenTarget.Permanent(creatureId2)
        ))
        fun gathered(pipeline: CompositeEffect): List<EntityId> {
            val step = pipeline.effects.first() as GatherCardsEffect
            return executor.execute(state, step, ctx).updatedCollections.getValue(step.storeAs)
        }
        val others = GroupFilter.AllCreatures.otherThanTarget()
        gathered(Patterns.Group.returnAllToHand(others)) shouldBe listOf(creatureId2, creatureId3)
        gathered(Effects.Pipeline { gather(others) } as CompositeEffect) shouldBe listOf(creatureId2, creatureId3)
        gathered(Effects.Pipeline { gather(others, excludeChosenTargets = true) } as CompositeEffect) shouldBe listOf(creatureId3)
    }

    test("linked exile keeps the source out and honors the triggering entity exclusion") {
        val state = battlefieldState(
            Triple(creatureId1, playerId, cardComponent("Bear", playerId)),
            Triple(creatureId2, playerId, cardComponent("Wolf", playerId)),
            Triple(creatureId3, playerId, cardComponent("Fox", playerId))
        )
        val ctx = context(playerId).copy(sourceId = creatureId1, triggeringEntityId = creatureId2)
        val pipeline = Patterns.Exile.exileGroupAndLink(GroupFilter.AllCreatures.otherThanTriggeringEntity())
        val step = pipeline.effects.first() as GatherCardsEffect
        executor.execute(state, step, ctx).updatedCollections.getValue(step.storeAs) shouldBe listOf(creatureId3)
    }

    test("player restrictions intersect the group and missing targets select nobody") {
        val state = battlefieldState(
            Triple(creatureId1, playerId, cardComponent("Bear", playerId)),
            Triple(creatureId2, opponentId, cardComponent("Wolf", opponentId))
        ).copy(turnOrder = listOf(playerId, opponentId))
        fun gathered(group: GroupFilter, player: Player): List<EntityId> {
            val step = GatherCardsEffect(CardSource.BattlefieldMatching(group, player), "group")
            return executor.execute(state, step, context(playerId)).updatedCollections["group"].orEmpty()
        }
        gathered(GroupFilter.AllCreatures, Player.TargetPlayer).shouldBeEmpty()
        gathered(GroupFilter.AllCreatures, Player.EachOpponent) shouldBe listOf(creatureId2)
        gathered(GroupFilter.AllCreaturesOpponentsControl, Player.You).shouldBeEmpty()
    }

    test("including attachments cannot reintroduce an excluded target") {
        val state = battlefieldState(
            Triple(creatureId1, playerId, cardComponent("Bear", playerId)),
            Triple(enchantmentId, playerId, cardComponent("Aura", playerId, setOf(CardType.ENCHANTMENT)))
        ).updateEntity(creatureId1) { it.with(AttachmentsComponent(listOf(enchantmentId))) }
        val ctx = context(playerId).copy(targets = listOf(ChosenTarget.Permanent(enchantmentId)))
        val source = CardSource.BattlefieldMatching(GroupFilter.AllCreatures.otherThanTarget(), includeAttachments = true)
        val result = executor.execute(state, GatherCardsEffect(source, "group"), ctx)
        result.updatedCollections["group"] shouldBe listOf(creatureId1)
    }

    test("gathers all permanents on the battlefield when no filter") {
        val state = battlefieldState(
            Triple(creatureId1, playerId, cardComponent("Bear", playerId)),
            Triple(creatureId2, opponentId, cardComponent("Wolf", opponentId))
        )

        val result = executor.execute(state, gatherEffect(), context(playerId))

        result.outcome shouldBe Outcome.Done
        result.updatedCollections["gathered"]!!.shouldContainExactlyInAnyOrder(creatureId1, creatureId2)
    }

    test("filters by card type — only creatures") {
        val creature = cardComponent("Bear", playerId, cardTypes = setOf(CardType.CREATURE))
        val enchantment = cardComponent("Pacifism", playerId, cardTypes = setOf(CardType.ENCHANTMENT))
        val state = battlefieldState(
            Triple(creatureId1, playerId, creature),
            Triple(enchantmentId, playerId, enchantment)
        )

        val filter = GameObjectFilter.Creature
        val result = executor.execute(state, gatherEffect(filter), context(playerId))

        result.outcome shouldBe Outcome.Done
        result.updatedCollections["gathered"]!!.shouldContainExactlyInAnyOrder(creatureId1)
    }

    test("filters by subtype") {
        val goblin = cardComponent("Goblin Piker", playerId, subtypes = setOf(Subtype.GOBLIN))
        val elf = cardComponent("Llanowar Elves", playerId, subtypes = setOf(Subtype.ELF))
        val state = battlefieldState(
            Triple(creatureId1, playerId, goblin),
            Triple(creatureId2, playerId, elf)
        )

        val filter = GameObjectFilter.Creature.withSubtype(Subtype.GOBLIN)
        val result = executor.execute(state, gatherEffect(filter), context(playerId))

        result.outcome shouldBe Outcome.Done
        result.updatedCollections["gathered"]!!.shouldContainExactlyInAnyOrder(creatureId1)
    }

    test("gathers from both players' battlefields with Player.Each") {
        val state = battlefieldState(
            Triple(creatureId1, playerId, cardComponent("Bear", playerId)),
            Triple(creatureId2, opponentId, cardComponent("Wolf", opponentId)),
            Triple(creatureId3, opponentId, cardComponent("Elk", opponentId))
        )

        val result = executor.execute(state, gatherEffect(), context(playerId))

        result.outcome shouldBe Outcome.Done
        result.updatedCollections["gathered"]!!.shouldContainExactlyInAnyOrder(creatureId1, creatureId2, creatureId3)
    }

    test("gathers only controller's permanents with Player.You") {
        val state = battlefieldState(
            Triple(creatureId1, playerId, cardComponent("Bear", playerId)),
            Triple(creatureId2, opponentId, cardComponent("Wolf", opponentId))
        )

        val result = executor.execute(state, gatherEffect(player = Player.You), context(playerId))

        result.outcome shouldBe Outcome.Done
        result.updatedCollections["gathered"]!!.shouldContainExactlyInAnyOrder(creatureId1)
    }

    test("returns empty collection when no permanents match") {
        val enchantment = cardComponent("Pacifism", playerId, cardTypes = setOf(CardType.ENCHANTMENT))
        val state = battlefieldState(
            Triple(enchantmentId, playerId, enchantment)
        )

        val filter = GameObjectFilter.Creature
        val result = executor.execute(state, gatherEffect(filter), context(playerId))

        result.outcome shouldBe Outcome.Done
        result.updatedCollections["gathered"]!!.shouldBeEmpty()
    }

    test("returns empty collection when battlefield is empty") {
        val state = GameState()
            .withEntity(playerId, ComponentContainer())
            .withEntity(opponentId, ComponentContainer())

        val result = executor.execute(state, gatherEffect(), context(playerId))

        result.outcome shouldBe Outcome.Done
        result.updatedCollections["gathered"]!!.shouldBeEmpty()
    }

    test("uses projected state — type-changing continuous effect is respected") {
        // Create a land that has a continuous effect making it a creature
        val land = cardComponent("Mishra's Factory", playerId, cardTypes = setOf(CardType.LAND))
        val creature = cardComponent("Bear", playerId, cardTypes = setOf(CardType.CREATURE))
        val state = battlefieldState(
            Triple(creatureId1, playerId, land),
            Triple(creatureId2, playerId, creature)
        ).copy(
            floatingEffects = listOf(
                ActiveFloatingEffect(
                    id = EntityId.generate(),
                    effect = FloatingEffectData(
                        layer = Layer.TYPE,
                        modification = SerializableModification.AddType(CardType.CREATURE.name),
                        affectedEntities = setOf(creatureId1)
                    ),
                    duration = Duration.EndOfTurn,
                    sourceId = null,
                    controllerId = playerId,
                    timestamp = 1L
                )
            )
        )

        // Filter for creatures — should find both the natural creature AND the animated land
        val filter = GameObjectFilter.Creature
        val result = executor.execute(state, gatherEffect(filter), context(playerId))

        result.outcome shouldBe Outcome.Done
        result.updatedCollections["gathered"]!!.shouldContainExactlyInAnyOrder(creatureId1, creatureId2)
    }
})

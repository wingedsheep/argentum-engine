package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * [ResolutionFilterBaker.bindChosenValues]: a filter that outlives its resolution has every
 * choice it reads ("the chosen type", "the color of your choice") pinned to that choice — read
 * live off the source, or as the source last existed once it has gone — and is refused (null)
 * when the choice was never made.
 */
class ResolutionFilterBakerChosenValuesTest : FunSpec({

    val player = EntityId.generate()
    val source = EntityId.generate()

    fun stateWithChoice(type: String?): GameState {
        val container = if (type == null) ComponentContainer()
        else ComponentContainer().with(
            CastChoicesComponent(chosen = mapOf(ChoiceSlot.CREATURE_TYPE to ChoiceValue.TextChoice(type)))
        )
        return GameState().withEntity(player, ComponentContainer()).withEntity(source, container)
    }

    val context = EffectContext(sourceId = source, controllerId = player)
    val ofChosenType = GameObjectFilter.Any.withChosenSubtype()

    test("the chosen type on the source becomes a fixed subtype") {
        ResolutionFilterBaker.bindChosenValues(ofChosenType, context, stateWithChoice("Bear"))!!
            .cardPredicates shouldBe listOf(CardPredicate.HasSubtype(Subtype("Bear")))
    }

    test("a source that has left is read from its last-known snapshot") {
        val departed = context.copy(
            lastKnownSourceSnapshot = EntitySnapshot(
                entityId = source,
                textChoices = mapOf(ChoiceSlot.CREATURE_TYPE to "Elf")
            )
        )
        val state = GameState().withEntity(player, ComponentContainer())
        ResolutionFilterBaker.bindChosenValues(ofChosenType, departed, state)!!
            .cardPredicates shouldBe listOf(CardPredicate.HasSubtype(Subtype("Elf")))
    }

    test("choices nested in Or and anyOf are bound too") {
        val nested = GameObjectFilter(
            cardPredicates = listOf(CardPredicate.Or(listOf(CardPredicate.HasChosenSubtype, CardPredicate.IsCreature))),
            anyOf = listOf(GameObjectFilter.Any.withChosenSubtype())
        )
        val bound = ResolutionFilterBaker.bindChosenValues(nested, context, stateWithChoice("Bear"))!!
        bound.cardPredicates shouldBe listOf(
            CardPredicate.Or(listOf(CardPredicate.HasSubtype(Subtype("Bear")), CardPredicate.IsCreature))
        )
        bound.anyOf.single().cardPredicates shouldBe listOf(CardPredicate.HasSubtype(Subtype("Bear")))
    }

    test("the color chosen while resolving becomes a fixed color") {
        val filter = GameObjectFilter(cardPredicates = listOf(CardPredicate.HasChosenColor))
        ResolutionFilterBaker.bindChosenValues(filter, context.copy(chosenColor = Color.RED), stateWithChoice(null))!!
            .cardPredicates shouldBe listOf(CardPredicate.HasColor(Color.RED))
    }

    test("a choice that was never made refuses the filter") {
        ResolutionFilterBaker.bindChosenValues(ofChosenType, context, stateWithChoice(null)) shouldBe null
    }

    test("a filter that reads no choice is returned unchanged") {
        val creature = GameObjectFilter.Creature
        ResolutionFilterBaker.bindChosenValues(creature, context, stateWithChoice(null)) shouldBe creature
    }
})

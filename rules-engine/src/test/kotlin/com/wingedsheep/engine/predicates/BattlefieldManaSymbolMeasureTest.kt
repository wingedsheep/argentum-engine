package com.wingedsheep.engine.predicates

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.IncreasesDevotionComponent
import com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.costs.CardMeasure
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.Aggregation
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * [DynamicAmount.AggregateBattlefield.measure] with [CardMeasure.ColoredManaSymbols] — chroma over
 * permanents, "the number of green mana symbols in the mana costs of permanents you control"
 * (Primalcrux). Unlike devotion it takes no devotion bonus; like every battlefield aggregate it
 * reads control and skips phased-out permanents; a face-down permanent has no mana cost.
 */
class BattlefieldManaSymbolMeasureTest : FunSpec({

    val you = EntityId.generate()
    val opponent = EntityId.generate()

    class Board {
        var state: GameState = GameState().withEntity(you, ComponentContainer()).withEntity(opponent, ComponentContainer())
        fun add(
            owner: EntityId,
            cost: String,
            controller: EntityId = owner,
            type: CardType = CardType.CREATURE,
            extra: (ComponentContainer) -> ComponentContainer = { it },
        ): EntityId {
            val id = EntityId.generate()
            state = state.withEntity(
                id,
                extra(
                    ComponentContainer()
                        .with(CardComponent(cardDefinitionId = cost, name = cost, manaCost = ManaCost.parse(cost),
                            typeLine = TypeLine(cardTypes = setOf(type)), ownerId = owner))
                        .with(OwnerComponent(owner))
                        .with(ControllerComponent(controller))
                )
            ).addToZone(ZoneKey(owner, Zone.BATTLEFIELD), id)
            return id
        }
        fun eval(amount: DynamicAmount) =
            PredicateEvaluator(cardRegistry = CardRegistry()).amounts.evaluate(state, amount, EffectContext(sourceId = null, controllerId = you))
    }

    val greenPips = DynamicAmounts.battlefield(Player.You).sumManaSymbols(Color.GREEN)

    test("sums green pips across your permanents, hybrid included, generic and other colours not") {
        val b = Board()
        b.add(you, "{G}{G}{G}{G}{G}{G}")
        b.add(you, "{1}{G/W}{G/W}")
        b.add(you, "{X}{2}{R}")
        b.add(you, "", type = CardType.LAND)
        b.eval(greenPips) shouldBe 8
    }

    test("only permanents you control count, by controller rather than owner") {
        val b = Board()
        b.add(you, "{G}")
        b.add(opponent, "{G}{G}")
        b.add(opponent, "{G}{G}{G}", controller = you)
        b.eval(greenPips) shouldBe 4
    }

    test("a face-down permanent weighs nothing and a phased-out one isn't counted") {
        val b = Board()
        b.add(you, "{G}")
        b.add(you, "{G}{G}") { it.with(FaceDownComponent) }
        b.add(you, "{G}{G}{G}") { it.with(PhasedOutComponent(phasedOutByController = you)) }
        b.eval(greenPips) shouldBe 1
    }

    test("chroma is not devotion: a devotion bonus doesn't add to it") {
        val b = Board()
        b.add(you, "{G}{G}")
        b.add(you, "{3}", type = CardType.ARTIFACT) { it.with(IncreasesDevotionComponent(1)) }
        b.eval(greenPips) shouldBe 2
        b.eval(DynamicAmount.DevotionTo(listOf(Color.GREEN))) shouldBe 3
    }

    test("the filter narrows which permanents are weighed, and MAX takes the heaviest") {
        val b = Board()
        b.add(you, "{G}{G}")
        b.add(you, "{G}{G}{G}", type = CardType.ENCHANTMENT)
        b.eval(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).sumManaSymbols(Color.GREEN)) shouldBe 2
        b.eval(
            DynamicAmount.AggregateBattlefield(Player.You, aggregation = Aggregation.MAX,
                measure = CardMeasure.ColoredManaSymbols(listOf(Color.GREEN)))
        ) shouldBe 3
    }

    test("the amount describes itself in chroma's words") {
        greenPips.description shouldBe "the number of green mana symbols in the mana costs of permanents you control"
    }
})

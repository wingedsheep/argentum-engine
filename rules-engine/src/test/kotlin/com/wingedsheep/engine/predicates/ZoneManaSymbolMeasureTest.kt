package com.wingedsheep.engine.predicates

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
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
 * [DynamicAmount.AggregateZone.measure] with [CardMeasure.ColoredManaSymbols] — chroma over a zone,
 * "the number of black mana symbols in the mana costs of cards in your graveyard" (Umbra Stalker).
 * Its rulings: only mana costs count (never text-box symbols), and hybrid symbols count for each
 * of their colours.
 */
class ZoneManaSymbolMeasureTest : FunSpec({

    val you = EntityId.generate()
    val opponent = EntityId.generate()

    fun state(yours: List<String>, theirs: List<String> = emptyList()): GameState {
        var state = GameState().withEntity(you, ComponentContainer()).withEntity(opponent, ComponentContainer())
        fun add(owner: EntityId, cost: String, type: CardType = CardType.SORCERY) {
            val id = EntityId.generate()
            state = state.withEntity(
                id,
                ComponentContainer()
                    .with(CardComponent(cardDefinitionId = cost, name = cost, manaCost = ManaCost.parse(cost),
                        typeLine = TypeLine(cardTypes = setOf(type)), ownerId = owner))
                    .with(OwnerComponent(owner))
                    .with(ControllerComponent(owner))
            ).addToZone(ZoneKey(owner, Zone.GRAVEYARD), id)
        }
        yours.forEach { add(you, it) }
        theirs.forEach { add(opponent, it) }
        return state
    }

    fun GameState.eval(amount: DynamicAmount) =
        PredicateEvaluator(cardRegistry = CardRegistry()).amounts.evaluate(this, amount, EffectContext(sourceId = null, controllerId = you))

    val blackPips = DynamicAmounts.zone(Player.You, Zone.GRAVEYARD).sumManaSymbols(Color.BLACK)

    test("sums the black symbols across every card's mana cost") {
        state(listOf("{4}{B}{B}{B}", "{1}{B}", "{2}{R}")).eval(blackPips) shouldBe 4
    }

    test("generic, {X} and other colours count for nothing") {
        state(listOf("{X}{X}{5}", "{G}{G}{U}", "")).eval(blackPips) shouldBe 0
    }

    test("hybrid and Phyrexian pips count for their colour; a pip two asked colours share counts once") {
        state(listOf("{3}{B/R}{B/R}", "{B/P}")).eval(blackPips) shouldBe 3
        state(listOf("{B/R}{B}{R}")).eval(
            DynamicAmounts.zone(Player.You, Zone.GRAVEYARD).sumManaSymbols(Color.BLACK, Color.RED)
        ) shouldBe 3
    }

    test("only the named player's graveyard counts") {
        state(listOf("{B}"), theirs = listOf("{B}{B}{B}")).eval(blackPips) shouldBe 1
    }

    test("an empty graveyard is zero") {
        state(emptyList()).eval(blackPips) shouldBe 0
    }

    test("the filter narrows which cards are weighed, and MAX takes the heaviest single card") {
        val s = state(listOf("{B}{B}", "{B}{B}{B}"))
        s.eval(
            DynamicAmount.AggregateZone(Player.You, Zone.GRAVEYARD, GameObjectFilter.Creature, Aggregation.SUM,
                measure = CardMeasure.ColoredManaSymbols(listOf(Color.BLACK)))
        ) shouldBe 0
        s.eval(
            DynamicAmount.AggregateZone(Player.You, Zone.GRAVEYARD, aggregation = Aggregation.MAX,
                measure = CardMeasure.ColoredManaSymbols(listOf(Color.BLACK)))
        ) shouldBe 3
    }

    test("the amount describes itself in chroma's words") {
        blackPips.description shouldBe "the number of black mana symbols in the mana costs of cards in your graveyard"
    }
})

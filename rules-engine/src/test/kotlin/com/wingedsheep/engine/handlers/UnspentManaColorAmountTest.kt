package com.wingedsheep.engine.handlers

import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * `DynamicAmount.UnspentMana(player, manaType)`: with no type it is the whole pool (Ozai); with a
 * type it counts only that type, restricted entries of that type included (Omnath, Locus of
 * Mana's "each unspent green mana you have"); colorless is a type of its own (Doubling Cube).
 */
class UnspentManaColorAmountTest : FunSpec({

    val evaluator = PredicateEvaluator(cardRegistry = null).amounts
    val you = EntityId.generate()

    fun stateWith(pool: ManaPoolComponent): GameState =
        GameState().withEntity(you, ComponentContainer().with(pool))

    fun GameState.unspent(color: Color?) = evaluator.evaluate(
        this,
        DynamicAmounts.unspentMana(Player.You, color),
        EffectContext(sourceId = null, controllerId = you)
    )

    val pool = ManaPoolComponent(green = 2, red = 3, colorless = 1)
        .addRestricted(Color.GREEN, 1, ManaRestriction.CreatureSpellsOnly)
        .addRestricted(Color.RED, 1, ManaRestriction.CreatureSpellsOnly)
        .addRestricted(null, 1, ManaRestriction.CreatureSpellsOnly)

    test("a colour counts its unrestricted and restricted units only") {
        val state = stateWith(pool)
        state.unspent(Color.GREEN) shouldBe 3
        state.unspent(Color.RED) shouldBe 4
        state.unspent(Color.BLUE) shouldBe 0
    }

    test("colorless is a type of its own, restricted colorless included") {
        evaluator.evaluate(
            stateWith(pool),
            DynamicAmounts.unspentMana(Player.You, ManaType.COLORLESS),
            EffectContext(sourceId = null, controllerId = you)
        ) shouldBe 2
    }

    test("no colour is still the whole pool") {
        stateWith(pool).unspent(null) shouldBe 9
    }

    test("a player with no mana pool component reads zero") {
        GameState().withEntity(you, ComponentContainer()).unspent(Color.GREEN) shouldBe 0
    }
})

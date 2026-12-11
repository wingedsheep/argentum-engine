package com.wingedsheep.engine.predicates

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.components.player.DamageReceivedThisTurnComponent
import com.wingedsheep.engine.state.components.player.LossReason
import com.wingedsheep.engine.state.components.player.PlayerLostComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "The damage dealt to your opponents this turn" (Notorious Throng) and its noncombat slice
 * (Chandra's Incinerator) keep counting damage dealt to an opponent who has since lost the game:
 * `TurnTracker.DAMAGE_RECEIVED` / `NONCOMBAT_DAMAGE_RECEIVED` over `Player.EachOpponent` widen back
 * past the active-player filter to every opposing seat in turn order.
 */
class DamageToDepartedOpponentsTest : FunSpec({
    val evaluator = PredicateEvaluator(cardRegistry = null)

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
        replaceState(state.updateEntity(player2) {
            it.withComponent(DamageReceivedThisTurnComponent(amount = 5, noncombatAmount = 2))
        })
    }

    fun GameTestDriver.amount(amount: DynamicAmount): Int =
        evaluator.amounts.evaluate(state, amount, EffectContext(sourceId = null, controllerId = player1))

    fun GameTestDriver.opponentLoses() =
        replaceState(state.updateEntity(player2) { it.withComponent(PlayerLostComponent(LossReason.LIFE_ZERO)) })

    test("damage to an opponent still in the game counts") {
        val d = driver()
        d.amount(DynamicAmounts.damageReceivedThisTurn(Player.EachOpponent)) shouldBe 5
        d.amount(DynamicAmounts.noncombatDamageReceivedThisTurn()) shouldBe 2
    }

    test("damage to an opponent who has since lost the game still counts") {
        val d = driver()
        d.opponentLoses()
        d.amount(DynamicAmounts.damageReceivedThisTurn(Player.EachOpponent)) shouldBe 5
        d.amount(DynamicAmounts.noncombatDamageReceivedThisTurn()) shouldBe 2
    }

    test("your own damage taken never counts as your opponents'") {
        val d = driver()
        d.replaceState(d.state.updateEntity(d.player1) { it.withComponent(DamageReceivedThisTurnComponent(amount = 4)) })
        d.opponentLoses()
        d.amount(DynamicAmounts.damageReceivedThisTurn(Player.You)) shouldBe 4
        d.amount(DynamicAmounts.damageReceivedThisTurn(Player.EachOpponent)) shouldBe 5
    }
})

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.ProtectorOfTheWastes
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ProtectorOfTheWastesScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + ProtectorOfTheWastes)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("becoming monstrous exiles one enchantment from each player") {
        val d = game()
        val me = d.player1
        val opp = d.player2
        val dragon = d.putCreatureOnBattlefield(me, ProtectorOfTheWastes.name)
        val mine = d.putPermanentOnBattlefield(me, "Test Enchantment")
        val theirs = d.putPermanentOnBattlefield(opp, "Test Enchantment")
        d.giveMana(me, Color.WHITE, 5)
        d.submit(ActivateAbility(me, dragon, ProtectorOfTheWastes.activatedAbilities.single().id,
            paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
        d.bothPass()
        d.submitTargetSelection(me, listOf(mine, theirs)).error shouldBe null
        d.bothPass()
        d.getExile(me) shouldBe listOf(mine)
        d.getExile(opp) shouldBe listOf(theirs)
        d.state.projectedState.getPower(dragon) shouldBe 8
    }
})

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.StunSniper
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Stun Sniper (Alara Reborn #100) — {R}{W} Creature — Human Archer 1/1.
 *
 * "{1}, {T}: This creature deals 1 damage to target creature. Tap that creature."
 */
class StunSniperScenarioTest : FunSpec({

    test("it deals 1 damage to the target creature and taps it") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + StunSniper)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)

        val sniper = driver.putCreatureOnBattlefield(me, "Stun Sniper")
        driver.removeSummoningSickness(sniper)
        val bears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        driver.isTapped(bears) shouldBe false

        driver.giveColorlessMana(me, 1)
        driver.submitSuccess(
            ActivateAbility(
                playerId = me,
                sourceId = sniper,
                abilityId = StunSniper.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(bears)),
            )
        )
        var guard = 0
        while (driver.state.stack.isNotEmpty() && guard++ < 10) driver.bothPass()

        driver.isTapped(sniper) shouldBe true
        driver.isTapped(bears) shouldBe true
        driver.state.getEntity(bears)?.get<DamageComponent>()?.amount shouldBe 1
    }
})

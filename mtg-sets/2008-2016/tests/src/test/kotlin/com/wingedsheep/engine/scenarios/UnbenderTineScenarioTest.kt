package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.UnbenderTine
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Unbender Tine (Alara Reborn #15) — {2}{W}{U} Artifact.
 *
 * "{T}: Untap another target permanent."
 */
class UnbenderTineScenarioTest : FunSpec({

    test("it untaps another target permanent") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + UnbenderTine)
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!

        val tine = driver.putPermanentOnBattlefield(me, "Unbender Tine")
        val land = driver.putLandOnBattlefield(me, "Island")
        driver.tapPermanent(land)

        driver.submitSuccess(
            ActivateAbility(
                playerId = me,
                sourceId = tine,
                abilityId = UnbenderTine.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(land)),
            )
        )
        var guard = 0
        while (driver.state.stack.isNotEmpty() && guard++ < 10) driver.bothPass()

        driver.isTapped(tine) shouldBe true
        driver.isTapped(land) shouldBe false
    }

    test("it can't target itself") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + UnbenderTine)
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!

        val tine = driver.putPermanentOnBattlefield(me, "Unbender Tine")

        val result = driver.submit(
            ActivateAbility(
                playerId = me,
                sourceId = tine,
                abilityId = UnbenderTine.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(tine)),
            )
        )
        (result.error != null) shouldBe true
    }
})

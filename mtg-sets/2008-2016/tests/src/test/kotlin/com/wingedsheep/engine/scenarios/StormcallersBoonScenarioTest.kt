package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.StormcallersBoon
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Stormcaller's Boon (Alara Reborn #13) — {2}{W}{U} Enchantment.
 *
 * "Sacrifice this enchantment: Creatures you control gain flying until end of turn.
 * Cascade"
 */
class StormcallersBoonScenarioTest : FunSpec({

    test("sacrificing it gives only your creatures flying until end of turn") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + StormcallersBoon)
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)

        val boon = driver.putPermanentOnBattlefield(me, "Stormcaller's Boon")
        val bears = driver.putCreatureOnBattlefield(me, "Grizzly Bears")
        val lions = driver.putCreatureOnBattlefield(me, "Savannah Lions")
        val theirs = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")

        driver.submitSuccess(
            ActivateAbility(
                playerId = me,
                sourceId = boon,
                abilityId = StormcallersBoon.activatedAbilities.single().id,
            )
        )
        var guard = 0
        while (driver.state.stack.isNotEmpty() && guard++ < 10) driver.bothPass()

        driver.findPermanent(me, "Stormcaller's Boon") shouldBe null
        val projected = driver.state.projectedState
        projected.hasKeyword(bears, Keyword.FLYING) shouldBe true
        projected.hasKeyword(lions, Keyword.FLYING) shouldBe true
        projected.hasKeyword(theirs, Keyword.FLYING) shouldBe false

        driver.passPriorityUntil(Step.UPKEEP)
        driver.state.projectedState.hasKeyword(bears, Keyword.FLYING) shouldBe false
    }
})

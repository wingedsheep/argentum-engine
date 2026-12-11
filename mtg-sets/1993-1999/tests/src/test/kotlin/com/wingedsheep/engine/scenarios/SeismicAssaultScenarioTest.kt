package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.exo.cards.SeismicAssault
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Seismic Assault (EXO #101): "Discard a land card: This enchantment deals 2 damage to any target."
 */
class SeismicAssaultScenarioTest : FunSpec({

    val abilityId = SeismicAssault.activatedAbilities.single().id

    fun newDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(SeismicAssault)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    test("discarding a land card deals 2 damage to any target") {
        val driver = newDriver()
        val you = driver.player1
        val opponent = driver.getOpponent(you)
        val assault = driver.putPermanentOnBattlefield(you, "Seismic Assault")
        val land = driver.putCardInHand(you, "Mountain")

        driver.submit(
            ActivateAbility(
                playerId = you,
                sourceId = assault,
                abilityId = abilityId,
                targets = listOf(ChosenTarget.Player(opponent)),
                costPayment = AdditionalCostPayment(discardedCards = listOf(land)),
            )
        ).error shouldBe null
        driver.bothPass()

        driver.state.getGraveyard(you).contains(land) shouldBe true
        driver.getLifeTotal(opponent) shouldBe 18
    }

    test("a nonland card can't pay the cost") {
        val driver = newDriver()
        val you = driver.player1
        val opponent = driver.getOpponent(you)
        val assault = driver.putPermanentOnBattlefield(you, "Seismic Assault")
        val bears = driver.putCardInHand(you, "Grizzly Bears")

        driver.submit(
            ActivateAbility(
                playerId = you,
                sourceId = assault,
                abilityId = abilityId,
                targets = listOf(ChosenTarget.Player(opponent)),
                costPayment = AdditionalCostPayment(discardedCards = listOf(bears)),
            )
        ).outcome shouldNotBe Outcome.Done
        driver.getLifeTotal(opponent) shouldBe 20
    }
})

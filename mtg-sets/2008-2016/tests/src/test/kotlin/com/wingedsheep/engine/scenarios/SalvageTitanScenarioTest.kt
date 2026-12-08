package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ala.cards.SalvageTitan
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Salvage Titan {4}{B}{B} — Artifact Creature — Golem 6/4 (ALA #84).
 *
 * "You may sacrifice three artifacts rather than pay this spell's mana cost.
 *  Exile three artifact cards from your graveyard: Return this card from your graveyard to your hand."
 *
 * Pins the ruling that the Titan may be one of the three artifact cards exiled to pay its own
 * graveyard ability — and, exiled that way, is not returned when the ability resolves.
 */
class SalvageTitanScenarioTest : FunSpec({

    val abilityId = SalvageTitan.activatedAbilities.first().id

    fun newDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(SalvageTitan))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    test("sacrificing three artifacts casts the Titan without mana") {
        val driver = newDriver()
        val me = driver.player1
        val fodder = List(3) { driver.putCreatureOnBattlefield(me, "Artifact Creature") }
        val titan = driver.putCardInHand(me, "Salvage Titan")

        driver.submit(
            CastSpell(
                playerId = me,
                cardId = titan,
                useAlternativeCost = true,
                alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
                additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = fodder),
            )
        ).error shouldBe null
        withClue("the three artifacts were sacrificed") {
            fodder.forEach { driver.state.getBattlefield().contains(it) shouldBe false }
        }
        driver.bothPass()

        driver.findPermanent(me, "Salvage Titan") shouldNotBe null
    }

    test("two artifacts aren't enough to pay the alternative cost") {
        val driver = newDriver()
        val me = driver.player1
        val fodder = List(2) { driver.putCreatureOnBattlefield(me, "Artifact Creature") }
        val titan = driver.putCardInHand(me, "Salvage Titan")

        driver.submit(
            CastSpell(
                playerId = me,
                cardId = titan,
                useAlternativeCost = true,
                alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
                additionalCostPayment = AdditionalCostPayment(sacrificedPermanents = fodder),
            )
        ).error shouldNotBe null
        fodder.forEach { driver.state.getBattlefield().contains(it) shouldBe true }
    }

    test("exiling three other artifact cards returns the Titan to hand") {
        val driver = newDriver()
        val me = driver.player1
        val titan = driver.putCardInGraveyard(me, "Salvage Titan")
        val others = List(3) { driver.putCardInGraveyard(me, "Artifact Creature") }

        driver.submitSuccess(
            ActivateAbility(
                playerId = me,
                sourceId = titan,
                abilityId = abilityId,
                costPayment = AdditionalCostPayment(exiledCards = others),
            )
        )
        driver.bothPass()

        withClue("the three other artifact cards paid the cost") {
            driver.getExile(me).containsAll(others) shouldBe true
        }
        driver.getHand(me).contains(titan) shouldBe true
    }

    test("the Titan may exile itself to pay, but then isn't returned") {
        val driver = newDriver()
        val me = driver.player1
        val titan = driver.putCardInGraveyard(me, "Salvage Titan")
        val others = List(2) { driver.putCardInGraveyard(me, "Artifact Creature") }

        driver.submitSuccess(
            ActivateAbility(
                playerId = me,
                sourceId = titan,
                abilityId = abilityId,
                costPayment = AdditionalCostPayment(exiledCards = others + titan),
            )
        )
        driver.bothPass()

        withClue("the Titan was exiled as part of the cost and stays there") {
            driver.getExile(me).contains(titan) shouldBe true
            driver.getHand(me).contains(titan) shouldBe false
        }
    }

    test("with only two artifact cards in the graveyard the ability can't be activated") {
        val driver = newDriver()
        val me = driver.player1
        val titan = driver.putCardInGraveyard(me, "Salvage Titan")
        driver.putCardInGraveyard(me, "Artifact Creature")

        driver.submitExpectFailure(
            ActivateAbility(playerId = me, sourceId = titan, abilityId = abilityId)
        )
        driver.getGraveyard(me).contains(titan) shouldBe true
    }
})

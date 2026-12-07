package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.arb.cards.FieldmistBorderpost
import com.wingedsheep.mtg.sets.definitions.inv.cards.CoastalTower
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Fieldmist Borderpost {1}{W}{U} — Artifact.
 *
 * "You may pay {1} and return a basic land you control to its owner's hand rather than pay this
 *  spell's mana cost. This artifact enters tapped. {T}: Add {W} or {U}."
 *
 * Pins the borderpost alternative cost on a permanent spell: {1} plus bouncing a basic land
 * (tapped or not, per the ruling) casts it; a nonbasic land can't pay; and it enters tapped either way.
 */
class FieldmistBorderpostScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(FieldmistBorderpost, CoastalTower))
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 20, startingPlayer = 1)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun borderpostCast(you: EntityId, card: EntityId, land: EntityId) = CastSpell(
        playerId = you,
        cardId = card,
        useAlternativeCost = true,
        alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
        additionalCostPayment = AdditionalCostPayment(bouncedPermanents = listOf(land)),
    )

    test("paying {1} and returning a basic land casts it, and it enters tapped") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val plains = driver.putLandOnBattlefield(you, "Plains")
        val borderpost = driver.putCardInHand(you, "Fieldmist Borderpost")
        driver.giveMana(you, Color.GREEN, 1)

        driver.submit(borderpostCast(you, borderpost, plains)).error shouldBe null
        driver.bothPass()

        driver.findPermanent(you, "Plains") shouldBe null
        driver.findCardInHand(you, "Plains") shouldNotBe null
        val onBattlefield = driver.findPermanent(you, "Fieldmist Borderpost")
        onBattlefield shouldNotBe null
        driver.isTapped(onBattlefield!!) shouldBe true
    }

    test("a nonbasic land can't pay the alternative cost") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val tower = driver.putLandOnBattlefield(you, "Coastal Tower")
        val borderpost = driver.putCardInHand(you, "Fieldmist Borderpost")
        driver.giveMana(you, Color.GREEN, 1)

        driver.submit(borderpostCast(you, borderpost, tower)).error shouldNotBe null

        driver.findPermanent(you, "Coastal Tower") shouldNotBe null
        driver.findCardInHand(you, "Fieldmist Borderpost") shouldNotBe null
    }
})

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.isd.cards.PastInFlames
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Past in Flames (ISD #155) — "Each instant and sorcery card in your graveyard gains flashback until
 * end of turn. The flashback cost is equal to its mana cost. Flashback {4}{R}"
 *
 * Proves the ruling that only cards already in the graveyard as it resolves gain flashback (a bolt
 * that hits the graveyard afterwards doesn't), and that its own printed flashback casts it from the
 * graveyard for {4}{R} and exiles it.
 */
class PastInFlamesScenarioTest : FunSpec({

    fun newDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(PastInFlames)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    test("grants flashback only to instants and sorceries in your graveyard as it resolves") {
        val driver = newDriver()
        val me = driver.player1
        val opp = driver.player2

        val earlyBolt = driver.putCardInGraveyard(me, "Lightning Bolt")
        val bears = driver.putCardInGraveyard(me, "Grizzly Bears")

        driver.giveMana(me, Color.RED, 4)
        val past = driver.putCardInHand(me, "Past in Flames")
        driver.submit(CastSpell(me, past, paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
        driver.bothPass()

        // A second bolt cast from hand afterwards reaches the graveyard too late to gain flashback.
        driver.giveMana(me, Color.RED, 1)
        val lateBolt = driver.putCardInHand(me, "Lightning Bolt")
        driver.submit(
            CastSpell(
                me, lateBolt,
                targets = listOf(ChosenTarget.Player(opp)),
                paymentStrategy = PaymentStrategy.FromPool
            )
        ).outcome shouldBe Outcome.Done
        driver.bothPass()
        driver.getGraveyard(me).contains(lateBolt) shouldBe true

        val granted = driver.state.grantedKeywordAbilities.map { it.entityId }.toSet()
        (earlyBolt in granted) shouldBe true
        (bears in granted) shouldBe false
        (lateBolt in granted) shouldBe false

        // The granted flashback costs the bolt's own {R}; it is exiled as it resolves.
        driver.giveMana(me, Color.RED, 1)
        driver.submit(
            CastSpell(
                me, earlyBolt,
                targets = listOf(ChosenTarget.Player(opp)),
                useAlternativeCost = true,
                alternativeCostType = AlternativeCostType.FLASHBACK,
                paymentStrategy = PaymentStrategy.FromPool
            )
        ).outcome shouldBe Outcome.Done
        driver.bothPass()

        driver.getLifeTotal(opp) shouldBe 14
        driver.getExile(me).contains(earlyBolt) shouldBe true
    }

    test("its own flashback {4}{R} casts it from the graveyard and exiles it") {
        val driver = newDriver()
        val me = driver.player1

        val bolt = driver.putCardInGraveyard(me, "Lightning Bolt")
        val past = driver.putCardInGraveyard(me, "Past in Flames")

        driver.giveMana(me, Color.RED, 5)
        driver.submit(
            CastSpell(
                me, past,
                useAlternativeCost = true,
                alternativeCostType = AlternativeCostType.FLASHBACK,
                paymentStrategy = PaymentStrategy.FromPool
            )
        ).outcome shouldBe Outcome.Done
        driver.bothPass()

        driver.getExile(me).contains(past) shouldBe true
        driver.state.grantedKeywordAbilities.any { it.entityId == bolt } shouldBe true
    }
})

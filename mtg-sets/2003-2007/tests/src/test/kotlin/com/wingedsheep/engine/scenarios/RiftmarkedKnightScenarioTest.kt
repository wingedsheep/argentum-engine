package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.OrderTriggersDecision
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.core.TriggerOrderResponse
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.RiftmarkedKnight
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Riftmarked Knight (PLC #14): suspending it yields a black Knight beside the free cast, in either order. */
class RiftmarkedKnightScenarioTest : FunSpec({

    fun tokens(driver: GameTestDriver, player: EntityId): List<EntityId> =
        driver.getCreatures(player).filter { driver.state.getEntity(it)!!.has<TokenComponent>() }

    /** Suspends the Knight and runs to the owner's third upkeep, with the countdown trigger resolved. */
    fun suspendAndCountDown(manualOrder: Boolean): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(RiftmarkedKnight))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val knight = driver.putCardInHand(me, "Riftmarked Knight")
        driver.giveMana(me, Color.WHITE, 3)
        driver.submitSuccess(SuspendCardFromHand(me, knight))
        if (manualOrder) driver.replaceState(driver.state.withManualTriggerOrdering(me, true))
        repeat(3) {
            do {
                driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
                driver.passPriorityUntil(Step.UPKEEP)
            } while (driver.activePlayer != me)
            tokens(driver, me) shouldHaveSize 0
            driver.bothPass()
        }
        return Triple(driver, me, knight)
    }

    test("the last time counter makes a 2/2 black Knight token and still offers the free cast") {
        val (driver, me, knight) = suspendAndCountDown(manualOrder = true)
        val order = driver.pendingDecision as OrderTriggersDecision
        driver.submitDecision(me, TriggerOrderResponse(order.id, listOf(1, 0)))
        driver.state.stack shouldHaveSize 2

        driver.bothPass()
        val token = tokens(driver, me).single()
        val projected = driver.state.projectedState
        projected.getPower(token) shouldBe 2
        projected.getToughness(token) shouldBe 2
        projected.getColors(token) shouldBe setOf(Color.BLACK.name)
        projected.hasKeyword(token, Keyword.FLANKING) shouldBe true
        projected.hasKeyword(token, Keyword.HASTE) shouldBe true
        projected.hasKeyword(token, "PROTECTION_FROM_WHITE") shouldBe true

        driver.bothPass()
        driver.submitYesNo(me, true)
        driver.bothPass()
        driver.findPermanent(me, "Riftmarked Knight") shouldBe knight
        driver.state.projectedState.hasKeyword(knight, Keyword.HASTE) shouldBe true
    }

    test("casting the Knight first doesn't stop the token, although the card has left exile") {
        // The default order resolves suspend's cast trigger first.
        val (driver, me, _) = suspendAndCountDown(manualOrder = false)
        driver.bothPass()
        driver.submitYesNo(me, true)
        driver.bothPass()
        driver.findPermanent(me, "Riftmarked Knight") shouldNotBe null
        tokens(driver, me) shouldHaveSize 0

        driver.bothPass()
        tokens(driver, me) shouldHaveSize 1
    }
})

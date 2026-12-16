package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.apc.cards.LlanowarWastes
import com.wingedsheep.mtg.sets.definitions.fut.cards.Imperiosaur
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Imperiosaur (FUT #145) — "Spend only mana produced by basic lands to cast this spell."
 * Live basic lands pay it, a nonbasic land never does, and floating mana counts only when a basic
 * land made it.
 */
class ImperiosaurScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(Imperiosaur, LlanowarWastes))
        d.initMirrorMatch(deck = Deck.of("Forest" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun offer(d: GameTestDriver, player: EntityId, card: EntityId) = d.legalActions(player).firstOrNull {
        val a = it.action
        a is CastSpell && a.cardId == card
    }

    fun pool(d: GameTestDriver, player: EntityId): ManaPoolComponent =
        d.state.getEntity(player)?.get<ManaPoolComponent>() ?: ManaPoolComponent()

    test("four Forests pay it and it resolves as a 5/5") {
        val d = driver()
        val p1 = d.player1
        val saurian = d.putCardInHand(p1, "Imperiosaur")
        val forests = List(4) { d.putLandOnBattlefield(p1, "Forest") }

        offer(d, p1, saurian)?.affordable shouldBe true
        d.submit(CastSpell(p1, saurian)).error shouldBe null
        forests.forEach { d.isTapped(it) shouldBe true }
        d.bothPass()
        d.findPermanent(p1, "Imperiosaur") shouldNotBe null
    }

    test("three Forests and a nonbasic land can't pay it") {
        val d = driver()
        val p1 = d.player1
        val saurian = d.putCardInHand(p1, "Imperiosaur")
        repeat(3) { d.putLandOnBattlefield(p1, "Forest") }
        val wastes = d.putLandOnBattlefield(p1, "Llanowar Wastes")

        (offer(d, p1, saurian)?.affordable ?: false) shouldBe false
        d.submit(CastSpell(p1, saurian)).error shouldNotBe null
        d.stackSize shouldBe 0
        d.isTapped(wastes) shouldBe false
    }

    test("floating Forest mana pays it; mana from no basic land stays in the pool") {
        val d = driver()
        val p1 = d.player1
        val saurian = d.putCardInHand(p1, "Imperiosaur")
        val forests = List(4) { d.putLandOnBattlefield(p1, "Forest") }
        d.giveMana(p1, Color.GREEN, 4)
        d.submit(CastSpell(p1, saurian, paymentStrategy = PaymentStrategy.FromPool)).error shouldNotBe null
        d.stackSize shouldBe 0

        forests.forEach {
            d.submit(ActivateAbility(p1, it, AbilityId.intrinsicMana(Color.GREEN.symbol))).error shouldBe null
        }
        pool(d, p1).green shouldBe 8
        d.submit(CastSpell(p1, saurian, paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
        d.stackSize shouldBe 1
        pool(d, p1).green shouldBe 4
        pool(d, p1).manaUnits.none { it.source.sourceId in forests } shouldBe true
    }
})

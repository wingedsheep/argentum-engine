package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Creeping Renaissance (ISD #174) — {3}{G}{G} Sorcery.
 *
 *   Choose a permanent type. Return all cards of the chosen type from your graveyard to your hand.
 *   Flashback {5}{G}{G}
 *
 * Pins the resolution-time card-type choice restricted to permanent types, read back by a
 * graveyard gather (an artifact creature counts for both "Artifact" and "Creature"), and the
 * flashback cast that exiles it.
 */
class CreepingRenaissanceScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.chooseType(type: String) {
        var guard = 0
        while (state.pendingDecision == null && state.stack.isNotEmpty() && guard++ < 10) bothPass()
        val decision = state.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        decision.options shouldContainExactlyInAnyOrder
            listOf("Artifact", "Battle", "Creature", "Enchantment", "Land", "Planeswalker")
        submitDecision(activePlayer!!, OptionChosenResponse(decision.id, decision.options.indexOf(type)))
            .error shouldBe null
        while (state.stack.isNotEmpty() && state.pendingDecision == null) bothPass()
    }

    test("returns every card of the chosen permanent type, leaving the rest") {
        val d = driver()
        val p = d.activePlayer!!
        val bears = d.putCardInGraveyard(p, "Grizzly Bears")
        val golem = d.putCardInGraveyard(p, "Artifact Creature")
        val bolt = d.putCardInGraveyard(p, "Lightning Bolt")
        val forest = d.putCardInGraveyard(p, "Forest")
        val opponentBears = d.putCardInGraveyard(d.getOpponent(p), "Grizzly Bears")

        val spell = d.putCardInHand(p, "Creeping Renaissance")
        d.giveMana(p, Color.GREEN, 5)
        d.castSpell(p, spell).error shouldBe null
        d.chooseType("Creature")

        d.getHand(p) shouldContain bears
        d.getHand(p) shouldContain golem
        d.getGraveyard(p) shouldContain bolt
        d.getGraveyard(p) shouldContain forest
        d.getGraveyard(d.getOpponent(p)) shouldContain opponentBears
        d.getGraveyard(p) shouldContain spell
    }

    test("flashback from the graveyard returns the chosen type and exiles the spell") {
        val d = driver()
        val p = d.activePlayer!!
        val golem = d.putCardInGraveyard(p, "Artifact Creature")
        val bears = d.putCardInGraveyard(p, "Grizzly Bears")
        val spell = d.putCardInGraveyard(p, "Creeping Renaissance")
        d.giveMana(p, Color.GREEN, 7)
        d.submit(
            CastSpell(
                playerId = p,
                cardId = spell,
                useAlternativeCost = true,
                alternativeCostType = AlternativeCostType.FLASHBACK,
                paymentStrategy = PaymentStrategy.FromPool,
            )
        ).error shouldBe null
        d.chooseType("Artifact")

        d.getHand(p) shouldContain golem
        d.getHand(p) shouldNotContain bears
        d.getGraveyard(p) shouldContain bears
        d.getExile(p) shouldContain spell
    }
})

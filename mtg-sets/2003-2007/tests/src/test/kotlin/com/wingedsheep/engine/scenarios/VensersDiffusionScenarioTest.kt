package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.SuspendedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.VensersDiffusion
import com.wingedsheep.mtg.sets.definitions.tsp.cards.DurkwoodBaloth
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Venser's Diffusion — {2}{U} Instant (Future Sight).
 *
 * "Return target nonland permanent or suspended card to its owner's hand."
 */
class VensersDiffusionScenarioTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(VensersDiffusion, DurkwoodBaloth))
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("a suspended card goes back to hand, no longer suspended, and is cast later without haste") {
        val d = driver()
        val me = d.activePlayer!!
        val baloth = d.putCardInHand(me, "Durkwood Baloth")
        d.giveMana(me, Color.GREEN, 1)
        d.submitSuccess(SuspendCardFromHand(me, baloth))

        val diffusion = d.putCardInHand(me, "Venser's Diffusion")
        d.giveMana(me, Color.BLUE, 3)
        d.castSpellWithTargets(me, diffusion, listOf(ChosenTarget.Card(baloth, me, Zone.EXILE)))
            .outcome shouldBe Outcome.Done
        d.bothPass()

        d.getHand(me).contains(baloth) shouldBe true
        d.state.getEntity(baloth)?.has<SuspendedComponent>() shouldBe false
        (d.state.getEntity(baloth)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0) shouldBe 0

        d.giveMana(me, Color.GREEN, 6)
        d.castSpell(me, baloth).outcome shouldBe Outcome.Done
        d.bothPass()
        d.findPermanent(me, "Durkwood Baloth") shouldBe baloth
        d.state.projectedState.hasKeyword(baloth, Keyword.HASTE) shouldBe false
    }

    test("returns a nonland permanent, but can't target a land") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val bears = d.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        val land = d.putLandOnBattlefield(opponent, "Forest")
        val diffusion = d.putCardInHand(me, "Venser's Diffusion")
        d.giveMana(me, Color.BLUE, 3)
        d.castSpell(me, diffusion, listOf(land)).outcome shouldNotBe Outcome.Done
        d.castSpell(me, diffusion, listOf(bears)).outcome shouldBe Outcome.Done
        d.bothPass()
        d.getHand(opponent).contains(bears) shouldBe true
    }
})

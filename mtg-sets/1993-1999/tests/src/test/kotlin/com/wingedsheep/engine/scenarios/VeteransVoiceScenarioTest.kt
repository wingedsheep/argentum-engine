package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.all.cards.VeteransVoice
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class VeteransVoiceScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(VeteransVoice)
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("a newly arrived host can tap, but cannot target itself or pay again") {
        val d = driver()
        val me = d.player1
        val host = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        val other = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        val aura = d.putPermanentOnBattlefield(me, "Veteran's Voice")
        d.addComponent(aura, AttachedToComponent(host))
        d.addComponent(host, AttachmentsComponent(listOf(aura)))
        val activate = ActivateAbility(
            me, aura, VeteransVoice.activatedAbilities.single().id, listOf(ChosenTarget.Permanent(other))
        )
        d.submitExpectFailure(activate.copy(targets = listOf(ChosenTarget.Permanent(host))))
        d.submit(activate).error shouldBe null
        d.state.getEntity(host)!!.has<TappedComponent>() shouldBe true
        d.bothPass()
        d.state.projectedState.getPower(other) shouldBe 4
        d.state.projectedState.getToughness(other) shouldBe 3
        d.submitExpectFailure(activate)
    }
})

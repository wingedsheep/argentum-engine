package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.all.cards.BestialFury
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class BestialFuryScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(BestialFury)
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("moving the Aura after blocks does not redirect the trigger") {
        val d = driver()
        val me = d.player1
        val them = d.player2
        val attacking = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        val other = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        val blocker = d.putCreatureOnBattlefield(them, "Grizzly Bears")
        val aura = d.putPermanentOnBattlefield(me, "Bestial Fury")
        d.addComponent(aura, AttachedToComponent(attacking))
        d.addComponent(attacking, AttachmentsComponent(listOf(aura)))
        d.removeSummoningSickness(attacking)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(me, listOf(attacking), them).error shouldBe null
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareBlockers(them, mapOf(blocker to listOf(attacking))).error shouldBe null
        d.addComponent(aura, AttachedToComponent(other))
        d.addComponent(attacking, AttachmentsComponent(emptyList()))
        d.addComponent(other, AttachmentsComponent(listOf(aura)))
        d.bothPass()
        d.state.projectedState.getPower(attacking) shouldBe 6
        d.state.projectedState.hasKeyword(attacking, Keyword.TRAMPLE) shouldBe true
        d.state.projectedState.getPower(other) shouldBe 2
    }
})

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayLookAtLinkedExile
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** An activation cost whose filter names its own source is offered exactly when payment accepts it. */
class SourceRelativeActivationCostTest : FunSpec({

    fun relic(name: String, activationCost: AbilityCost) = card(name) {
        manaCost = "{2}"
        typeLine = "Artifact"
        staticAbility { ability = MayLookAtLinkedExile }
        activatedAbility {
            cost = activationCost
            effect = Effects.GainLife(1)
        }
    }

    val attached = GameObjectFilter.Artifact.attachedToSource()
    val exiler = relic("Test Exile Relic", Costs.PutFromExileIntoGraveyard(filter = GameObjectFilter.Any.exiledWithSource()))
    val tapper = relic("Test Tap Relic", Costs.TapPermanents(1, attached))
    val bouncer = relic("Test Bounce Relic", Costs.ReturnToHand(attached))
    val charm = card("Test Charm") {
        manaCost = "{1}"
        typeLine = "Artifact"
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(exiler, tapper, bouncer, charm))
        initMirrorMatch(Deck.of("Island" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.offer(source: EntityId) =
        legalActions(player1).firstOrNull { (it.action as? ActivateAbility)?.sourceId == source && it.affordable }

    test("a face-down card exiled with the source is offered and pays") {
        val d = driver()
        val source = d.putPermanentOnBattlefield(d.player1, "Test Exile Relic")
        val linked = d.putCardInExile(d.player2, "Grizzly Bears")
        val stray = d.putCardInExile(d.player2, "Grizzly Bears")
        listOf(linked, stray).forEach { d.addComponent(it, FaceDownComponent) }
        d.offer(source).shouldBeNull()

        d.addComponent(source, LinkedExileComponent(listOf(linked)))
        val offer = d.offer(source)!!
        offer.additionalCostInfo!!.validExileTargets shouldBe listOf(linked)
        val action = offer.action as ActivateAbility
        d.submit(action.copy(costPayment = AdditionalCostPayment(exiledCards = listOf(stray)))).error shouldNotBe null
        d.submit(action.copy(costPayment = AdditionalCostPayment(exiledCards = listOf(linked)))).error shouldBe null
        d.getGraveyard(d.player2) shouldContain linked
        d.offer(source).shouldBeNull()
    }

    test("tapping a permanent attached to the source") {
        val d = driver()
        val source = d.putPermanentOnBattlefield(d.player1, "Test Tap Relic")
        val charmId = d.putPermanentOnBattlefield(d.player1, "Test Charm")
        d.offer(source).shouldBeNull()

        d.addComponent(charmId, AttachedToComponent(source))
        val action = d.offer(source)!!.action as ActivateAbility
        d.submit(action.copy(costPayment = AdditionalCostPayment(tappedPermanents = listOf(charmId)))).error shouldBe null
        d.isTapped(charmId) shouldBe true
    }

    test("returning a permanent attached to the source to hand") {
        val d = driver()
        val source = d.putPermanentOnBattlefield(d.player1, "Test Bounce Relic")
        val charmId = d.putPermanentOnBattlefield(d.player1, "Test Charm")
        d.offer(source).shouldBeNull()

        d.addComponent(charmId, AttachedToComponent(source))
        val action = d.offer(source)!!.action as ActivateAbility
        d.submit(action.copy(costPayment = AdditionalCostPayment(bouncedPermanents = listOf(charmId)))).error shouldBe null
        d.getPermanents(d.player1) shouldNotContain charmId
    }
})

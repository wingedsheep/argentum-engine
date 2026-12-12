package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CancelDecisionResponse
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.Concede
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.GiftGivenEvent
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.stack.StackPlacement
import com.wingedsheep.engine.state.components.player.SkipNextTurnComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.engine.view.ClientStateTransformer
import com.wingedsheep.mtg.sets.definitions.blb.cards.DawnsTruce
import com.wingedsheep.mtg.sets.definitions.blc.cards.PerchProtection
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class GiftSpellCastTest : FunSpec({
    fun multiplayer() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(DawnsTruce, PerchProtection))
        initMultiplayer(List(3) { Deck.of("Plains" to 40) })
        passPriorityUntil(Step.PRECOMBAT_MAIN)
        repeat(2) { putLandOnBattlefield(player1, "Plains") }
    }

    test("cancel a gift before spending mana, then cast without promising") {
        val driver = multiplayer()
        val caster = driver.player1
        val card = driver.putCardInHand(caster, DawnsTruce.name)
        val cast = CastSpell(caster, card, chosenModes = listOf(1))
        driver.submit(cast).outcome.shouldBeInstanceOf<Outcome.Paused>()
        val question = driver.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        question.context.phase shouldBe DecisionPhase.CASTING
        question.canCancel shouldBe true
        driver.state.stack.size shouldBe 0
        driver.getUntappedLands(caster).size shouldBe 2
        driver.submitDecision(caster, CancelDecisionResponse(question.id)).error shouldBe null
        driver.state.getZone(caster, Zone.HAND).contains(card) shouldBe true
        driver.getUntappedLands(caster).size shouldBe 2
        driver.submitSuccess(cast.copy(chosenModes = listOf(0)))
        driver.state.getEntity(card)?.get<SpellOnStackComponent>()?.giftRecipient shouldBe null
    }

    test("an explicit recipient requires both the promised branch and a legal opponent") {
        val driver = multiplayer()
        val caster = driver.player1
        val card = driver.putCardInHand(caster, DawnsTruce.name)
        val cast = CastSpell(caster, card, chosenModes = listOf(1), giftRecipient = driver.player2)
        driver.submitExpectFailure(cast.copy(giftRecipient = caster))
        driver.submitExpectFailure(cast.copy(chosenModes = listOf(0)))
        driver.submitSuccess(cast)
        driver.state.getEntity(card)?.get<SpellOnStackComponent>()?.giftRecipient shouldBe driver.player2
    }

    test("the recipient is public before priority and a different controller's copy keeps the promise") {
        val driver = multiplayer()
        val caster = driver.player1
        val (copier, recipient) = driver.state.getOpponents(caster)
        val card = driver.putCardInHand(caster, DawnsTruce.name)
        driver.submit(CastSpell(caster, card)).outcome.shouldBeInstanceOf<Outcome.Paused>()
        val mode = driver.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        driver.submitDecision(caster, OptionChosenResponse(mode.id, 1)).error shouldBe null
        val choice = driver.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        driver.submitDecision(caster, OptionChosenResponse(choice.id, 1)).error shouldBe null
        driver.state.getEntity(card)?.get<SpellOnStackComponent>()?.giftRecipient shouldBe recipient
        val view = ClientStateTransformer(
            driver.cardRegistry, predicateEvaluator = PredicateEvaluator(cardRegistry = driver.cardRegistry)
        ).transform(driver.state, copier)
        val preview = view.cards.getValue(card)
        preview.giftRecipient shouldBe recipient
        preview.chosenModeDescriptions.single().startsWith("Promise a gift") shouldBe true
        val before = driver.state.getZone(recipient, Zone.HAND).size

        val copy = StackPlacement.putSpellCopy(driver.state, card, controllerId = copier)
        copy.outcome shouldBe Outcome.Done
        driver.replaceState(copy.state)
        driver.state.stack.size shouldBe 2
        for (draws in 1..2) {
            repeat(3) { driver.passPriority(requireNotNull(driver.state.priorityPlayerId)) }
            driver.pendingDecision shouldBe null
            driver.state.getZone(recipient, Zone.HAND).size shouldBe before + draws
        }
    }

    test("a departing recipient leaves the promised branch intact without granting anyone an extra turn") {
        val driver = multiplayer()
        val caster = driver.player1
        val recipient = driver.player2
        repeat(4) { driver.putLandOnBattlefield(caster, "Plains") }
        val card = driver.putCardInHand(caster, PerchProtection.name)
        driver.submitSuccess(CastSpell(caster, card, chosenModes = listOf(1), giftRecipient = recipient))
        driver.submitSuccess(Concede(recipient))
        driver.bothPass()
        driver.state.activePlayers.size shouldBe 2
        for (player in driver.state.activePlayers) {
            driver.state.getEntity(player)?.get<SkipNextTurnComponent>() shouldBe null
        }
        driver.events.filterIsInstance<GiftGivenEvent>().single().controllerId shouldBe caster
        driver.pendingDecision shouldBe null
    }
})

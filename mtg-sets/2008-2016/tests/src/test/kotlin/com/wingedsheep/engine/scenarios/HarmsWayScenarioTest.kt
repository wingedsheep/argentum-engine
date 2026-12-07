package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.NumberChosenResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ice.cards.Pyroclasm
import com.wingedsheep.mtg.sets.definitions.lea.cards.ProdigalSorcerer
import com.wingedsheep.mtg.sets.definitions.m10.cards.HarmsWay
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Harm's Way (M10 #14) — "The next 2 damage that a source of your choice would deal to you and/or
 * permanents you control this turn is dealt to any target instead."
 *
 * A 2-point pool keyed to the source chosen on resolution, covering you and your permanents; the
 * recipient is the target chosen on cast.
 */
class HarmsWayScenarioTest : FunSpec({

    fun newGame(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(HarmsWay, Pyroclasm, ProdigalSorcerer))
        initMirrorMatch(Deck.of("Plains" to 40), skipMulligans = true, startingPlayer = 1)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.resolveAll() {
        var passes = 0
        while (stackSize > 0 && passes++ < 20) {
            if (pendingDecision != null) return
            bothPass()
        }
    }

    fun GameTestDriver.chooseSource(you: EntityId, source: EntityId) {
        val decision = pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        decision.options.contains(source) shouldBe true
        submitCardSelection(you, listOf(source)).error shouldBe null
    }

    fun GameTestDriver.damageOn(id: EntityId) = state.getEntity(id)?.get<DamageComponent>()?.amount ?: 0

    fun GameTestDriver.castHarmsWay(you: EntityId, target: EntityId) {
        val harmsWay = putCardInHand(you, "Harm's Way")
        giveMana(you, Color.WHITE, 1)
        castSpell(you, harmsWay, targets = listOf(target)).error shouldBe null
        bothPass()
    }

    test("redirects 2 of a Bolt aimed at you to the target; you take the rest") {
        val d = newGame()
        val opponent = d.activePlayer!!
        val you = d.getOpponent(opponent)
        val enemyBears = d.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        val bolt = d.putCardInHand(opponent, "Lightning Bolt")
        d.giveMana(opponent, Color.RED, 1)
        d.castSpell(opponent, bolt, targets = listOf(you)).error shouldBe null
        d.passPriority(opponent)

        d.castHarmsWay(you, enemyBears)
        d.chooseSource(you, bolt)
        d.resolveAll()

        d.getLifeTotal(you) shouldBe 19
        d.findPermanent(opponent, "Grizzly Bears") shouldBe null
        d.state.floatingEffects.none { it.effect.modification is SerializableModification.RedirectNextDamage } shouldBe true
    }

    test("covers your creatures, and a 1-damage hit leaves 1 of the shield for later") {
        val d = newGame()
        val opponent = d.activePlayer!!
        val you = d.getOpponent(opponent)
        val yourBears = d.putCreatureOnBattlefield(you, "Grizzly Bears")
        val pinger = d.putCreatureOnBattlefield(opponent, "Prodigal Sorcerer")

        d.passPriority(opponent)
        d.castHarmsWay(you, opponent)
        d.chooseSource(you, pinger)
        d.resolveAll()

        d.removeSummoningSickness(pinger)
        d.submit(ActivateAbility(opponent, pinger, ProdigalSorcerer.script.activatedAbilities.single().id,
            targets = listOf(ChosenTarget.Permanent(yourBears)))).error shouldBe null
        d.resolveAll()
        d.damageOn(yourBears) shouldBe 0
        d.getLifeTotal(opponent) shouldBe 19
        val left = d.state.floatingEffects.single().effect.modification as SerializableModification.RedirectNextDamage
        left.amount shouldBe 1
    }

    test("damage from a source you didn't choose is dealt normally") {
        val d = newGame()
        val opponent = d.activePlayer!!
        val you = d.getOpponent(opponent)
        val enemyBears = d.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        val bolt = d.putCardInHand(opponent, "Lightning Bolt")
        d.giveMana(opponent, Color.RED, 1)
        d.castSpell(opponent, bolt, targets = listOf(you)).error shouldBe null
        d.passPriority(opponent)

        d.castHarmsWay(you, opponent)
        d.chooseSource(you, enemyBears)
        d.resolveAll()

        d.getLifeTotal(you) shouldBe 17
        d.getLifeTotal(opponent) shouldBe 20
    }

    test("a sweeper's simultaneous damage redirects only 2 in total, split as you choose") {
        val d = newGame()
        val opponent = d.activePlayer!!
        val you = d.getOpponent(opponent)
        val first = d.putCreatureOnBattlefield(you, "Grizzly Bears")
        val second = d.putCreatureOnBattlefield(you, "Grizzly Bears")

        val sweeper = d.putCardInHand(opponent, "Pyroclasm")
        d.giveMana(opponent, Color.RED, 2)
        d.castSpell(opponent, sweeper).error shouldBe null
        d.passPriority(opponent)

        d.castHarmsWay(you, opponent)
        d.chooseSource(you, sweeper)
        d.resolveAll()

        // One point from each Bears: both survive with 1 damage, and the opponent takes 2.
        var asked = 0
        while (d.pendingDecision is ChooseNumberDecision && asked++ < 4) {
            val allocation = d.pendingDecision as ChooseNumberDecision
            allocation.playerId shouldBe you
            d.submitDecision(you, NumberChosenResponse(allocation.id, 1)).error shouldBe null
        }
        asked shouldBe 1
        d.resolveAll()

        d.damageOn(first) shouldBe 1
        d.damageOn(second) shouldBe 1
        d.getLifeTotal(opponent) shouldBe 18
    }
})

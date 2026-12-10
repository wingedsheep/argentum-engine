package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.CombatResolutionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * An optional ("you may prevent") static [PreventDamage] — Battletide Alchemist's "If a source would
 * deal damage to a player, you may prevent X of that damage, where X is the number of Clerics you
 * control." The replacement's controller is asked per damage instance, for damage to any player, on
 * the combat and non-combat paths alike; declining lets the damage through.
 */
class OptionalDamagePreventionTest : FunSpec({
    val clericCount = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Cleric")).count()
    fun ward(name: String, typeLine: String) = card(name) {
        manaCost = "{0}"
        this.typeLine = typeLine
        power = 0
        toughness = 4
        replacementEffect(PreventDamage(
            amount = clericCount,
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.AnyPlayer),
            optional = true
        ))
    }
    val clericWard = ward("Optional Cleric Ward", "Creature — Kithkin Cleric")
    val wizardWard = ward("Optional Wizard Ward", "Creature — Kithkin Wizard")
    val cleric = card("Optional Plain Cleric") {
        manaCost = "{0}"
        typeLine = "Creature — Human Cleric"
        power = 1
        toughness = 1
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(clericWard, wizardWard, cleric))
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.bolt(target: EntityId) {
        giveMana(player1, Color.RED)
        castSpell(player1, putCardInHand(player1, "Lightning Bolt"), listOf(target)).error shouldBe null
        bothPass().error shouldBe null
    }

    fun GameTestDriver.answer(player: EntityId, yes: Boolean, prompt: String? = null) {
        val question = pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        question.playerId shouldBe player
        prompt?.let { "${question.prompt} ${question.yesText}".lowercase() shouldContain it.lowercase() }
        submitYesNo(player, yes).error shouldBe null
    }

    test("yes prevents X of the damage to its controller") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player2, clericWard.name)
        d.putCreatureOnBattlefield(d.player2, cleric.name)
        d.bolt(d.player2)
        d.answer(d.player2, yes = true, prompt = "Prevent 2")
        d.getLifeTotal(d.player2) shouldBe 19
        d.pendingDecision shouldBe null
    }

    test("no lets all the damage through") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player2, clericWard.name)
        d.bolt(d.player2)
        d.answer(d.player2, yes = false)
        d.getLifeTotal(d.player2) shouldBe 17
        d.pendingDecision shouldBe null
    }

    test("damage to an opponent is covered too, and the replacement's controller decides") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player1, clericWard.name)
        d.bolt(d.player2)
        d.answer(d.player1, yes = true, prompt = "prevent 1")
        d.getLifeTotal(d.player2) shouldBe 18

        d.bolt(d.player2)
        d.answer(d.player1, yes = false)
        d.getLifeTotal(d.player2) shouldBe 15
    }

    test("damage to a creature is not covered") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player2, clericWard.name)
        val bear = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.bolt(bear)
        d.pendingDecision shouldBe null
        d.assertInGraveyard(d.player2, "Grizzly Bears")
    }

    test("combat damage to a player asks as well") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player2, clericWard.name)
        d.putCreatureOnBattlefield(d.player2, cleric.name)
        val attacker = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        d.removeSummoningSickness(attacker)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(attacker), d.player2).error shouldBe null
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareNoBlockers(d.player2).error shouldBe null
        d.bothPass()
        if (d.pendingDecision is CombatResolutionDecision) d.confirmCombatDamage().error shouldBe null
        d.answer(d.player2, yes = true, prompt = "Centaur Courser would deal 3 damage to you")
        d.getLifeTotal(d.player2) shouldBe 19
        d.pendingDecision shouldBe null
    }

    test("with X = 0 nothing is asked and the damage is dealt") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player2, wizardWard.name)
        d.bolt(d.player2)
        d.pendingDecision shouldBe null
        d.getLifeTotal(d.player2) shouldBe 17
    }

    for ((firstYes, life) in listOf(true to 20, false to 19)) {
        test("two optional preventions each ask; the first answered ${if (firstYes) "yes" else "no"}") {
            val d = driver()
            d.putCreatureOnBattlefield(d.player2, clericWard.name)
            d.putCreatureOnBattlefield(d.player2, clericWard.name)
            d.bolt(d.player2)
            // The affected player orders the two replacements (CR 616.1), then each is offered.
            val order = d.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
            d.submitDecision(d.player2, OptionChosenResponse(order.id, 0)).error shouldBe null
            d.answer(d.player2, yes = firstYes, prompt = "Prevent 2")
            // After a yes, 1 damage remains for the second; after a no, all 3 still do.
            d.answer(d.player2, yes = true, prompt = if (firstYes) "Prevent 1" else "Prevent 2")
            d.getLifeTotal(d.player2) shouldBe life
            d.pendingDecision shouldBe null
        }
    }
})

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class MartyrsBondScenarioTest : FunSpec({
    test("one sacrifice per opponent can match either type of the departed artifact creature") {
        val d = GameTestDriver().apply { registerCards(TestCards.all) }
        val (caster, first, last) = d.initMultiplayer(List(3) { Deck.of("Swamp" to 40) })
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.putPermanentOnBattlefield(caster, "Martyr's Bond")
        val golem = d.putCreatureOnBattlefield(caster, "Artifact Creature")
        val bear = d.putCreatureOnBattlefield(first, "Grizzly Bears")
        val ring = d.putPermanentOnBattlefield(first, "Sol Ring")
        val enchantment = d.putPermanentOnBattlefield(first, "Test Enchantment")
        val secondRing = d.putPermanentOnBattlefield(last, "Sol Ring")
        val blade = d.putCardInHand(caster, "Doom Blade")
        d.giveMana(caster, Color.BLACK, 2)
        d.castSpellWithTargets(caster, blade, listOf(ChosenTarget.Permanent(golem))).error shouldBe null
        repeat(6) { d.passPriority(d.state.priorityPlayerId!!).error shouldBe null }
        val choice = d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        choice.playerId shouldBe first
        choice.options.toSet() shouldBe setOf(bear, ring)
        choice.maxSelections shouldBe 1
        d.submitDecision(first, CardsSelectedResponse(choice.id, listOf(bear))).error shouldBe null
        d.getGraveyard(first) shouldBe listOf(bear)
        d.getGraveyard(last) shouldBe listOf(secondRing)
        d.getPermanents(first).containsAll(listOf(ring, enchantment)) shouldBe true
    }
})

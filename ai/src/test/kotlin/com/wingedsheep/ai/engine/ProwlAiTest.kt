package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.player.ProwlDamageTypesThisTurnComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.KeywordAbility
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Prowl (CR 702.76a) reaches the AI as its own `CastWithProwl` offer once a Rogue it controlled
 * dealt combat damage to a player this turn; the AI should take the cheaper cast that also turns on
 * the card's prowl rider.
 */
class ProwlAiTest : FunSpec({

    val prowlCreature = card("Prowl AI Test Rogue") {
        manaCost = "{3}{U}"
        typeLine = "Creature — Faerie Rogue"
        power = 3
        toughness = 1
        keywordAbility(KeywordAbility.prowl("{2}{U}"))
        triggeredAbility {
            trigger = Triggers.self.enters()
            interveningIf = Conditions.ProwlCostWasPaid
            effect = Effects.DrawCards(1)
        }
    }

    test("after a Rogue of its connected this turn, the AI casts the prowl creature for its prowl cost") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + prowlCreature)
        d.initMirrorMatch(Deck.of("Island" to 40), skipMulligans = true)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val player = d.activePlayer!!
        val cardId = d.putCardInHand(player, prowlCreature.name)
        d.giveMana(player, Color.BLUE, 4)
        d.replaceState(d.state.updateEntity(player) { it.with(ProwlDamageTypesThisTurnComponent(setOf("Rogue"))) })

        val simulator = GameSimulator(d.services.cardRegistry)
        val offers = simulator.getLegalActions(d.state, player).filter { (it.action as? CastSpell)?.cardId == cardId }
        offers.map { it.actionType }.toSet() shouldBe setOf("CastSpell", "CastWithProwl")

        // The land drop may come first; the cast it makes after that is the one under test.
        val ai = AIPlayer.create(d.services.cardRegistry, player)
        var action = ai.chooseAction(d.state)
        if (action is com.wingedsheep.engine.core.PlayLand) {
            d.submit(action)
            action = ai.chooseAction(d.state)
        }
        val chosen = action.shouldBeInstanceOf<CastSpell>()
        chosen.cardId shouldBe cardId
        chosen.alternativeCostType shouldBe AlternativeCostType.PROWL
    }
})

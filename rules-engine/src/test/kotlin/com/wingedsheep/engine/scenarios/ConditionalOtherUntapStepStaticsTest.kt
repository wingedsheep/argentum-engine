package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.UntapDuringOtherUntapSteps
import com.wingedsheep.sdk.scripting.UntapFilteredDuringOtherUntapSteps
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "Untap … during each other player's untap step" statics wrapped in a condition (Quest for
 * Renewal's "as long as there are four or more quest counters") act only while the condition holds
 * at that untap step — read through the same standing-statics scan as the draw-step analogue.
 */
class ConditionalOtherUntapStepStaticsTest : FunSpec({
    val condAll = card("Conditional Other Untap All") {
        manaCost = "{1}"; typeLine = "Artifact"
        staticAbility { condition = Conditions.SourceIsUntapped; ability = UntapDuringOtherUntapSteps() }
    }
    val condFiltered = card("Conditional Other Untap Widgets") {
        manaCost = "{1}"; typeLine = "Artifact"
        staticAbility {
            condition = Conditions.SourceIsUntapped
            ability = CompositeStaticAbility(listOf(UntapFilteredDuringOtherUntapSteps(GameObjectFilter.Creature)))
        }
    }

    fun run(granter: String, tapGranter: Boolean): Triple<GameTestDriver, EntityId, EntityId> {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + listOf(condAll, condFiltered))
            initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        }
        val you = d.activePlayer!!
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val source = d.putPermanentOnBattlefield(you, granter)
        val bears = d.putPermanentOnBattlefield(you, "Grizzly Bears")
        d.tapPermanent(bears)
        if (tapGranter) d.tapPermanent(source)
        d.passPriorityUntil(Step.UPKEEP)
        d.activePlayer shouldBe d.getOpponent(you)
        return Triple(d, source, bears)
    }

    test("a conditional untap-all acts while its condition holds") {
        val (d, _, bears) = run("Conditional Other Untap All", tapGranter = false)
        d.isTapped(bears) shouldBe false
    }

    test("a conditional untap-all is inert while its condition fails") {
        val (d, source, bears) = run("Conditional Other Untap All", tapGranter = true)
        d.isTapped(bears) shouldBe true
        d.isTapped(source) shouldBe true
    }

    test("a conditional composite filtered untap acts only while its condition holds") {
        run("Conditional Other Untap Widgets", tapGranter = false).let { (d, _, bears) -> d.isTapped(bears) shouldBe false }
        run("Conditional Other Untap Widgets", tapGranter = true).let { (d, source, bears) ->
            d.isTapped(bears) shouldBe true
            d.isTapped(source) shouldBe true
        }
    }
})

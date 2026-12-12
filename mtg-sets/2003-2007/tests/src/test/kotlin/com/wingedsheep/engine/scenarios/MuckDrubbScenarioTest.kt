package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.MuckDrubb
import com.wingedsheep.mtg.sets.definitions.rav.cards.SeedsOfStrength
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Muck Drubb (PLC #76) — "When this creature enters, change the target of target spell that targets
 * only a single creature to this creature."
 */
class MuckDrubbScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(MuckDrubb, SeedsOfStrength))
        d.initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.targetsOf(spell: EntityId) = state.getEntity(spell)!!.get<TargetsComponent>()!!.targets

    /** Player 1 casts [spell] at [targets]; player 2 flashes in Muck Drubb and its trigger is put on the stack. */
    fun GameTestDriver.drubbInResponseTo(spell: String, targets: List<EntityId>, vararg mana: Color): Pair<EntityId, EntityId> {
        val card = putCardInHand(player1, spell)
        mana.forEach { giveMana(player1, it, 1) }
        castSpell(player1, card, targets).error shouldBe null
        passPriority(player1)
        val drubb = putCardInHand(player2, "Muck Drubb")
        giveMana(player2, Color.BLACK, 5)
        castSpell(player2, drubb).error shouldBe null
        bothPass()
        return card to drubb
    }

    test("a removal spell aimed at one creature hits Muck Drubb instead") {
        val d = driver()
        val bears = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val (bolt, drubb) = d.drubbInResponseTo("Lightning Bolt", listOf(bears), Color.RED)

        d.submitTargetSelection(d.player2, listOf(bolt)).error shouldBe null
        d.bothPass()
        d.targetsOf(bolt) shouldBe listOf(ChosenTarget.Permanent(drubb))

        d.bothPass()
        d.findPermanent(d.player2, "Grizzly Bears") shouldNotBe null
        d.findPermanent(d.player2, "Muck Drubb") shouldBe null
    }

    test("ruling: Seeds of Strength on one creature three times moves all three targets") {
        val d = driver()
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val (seeds, drubb) = d.drubbInResponseTo("Seeds of Strength", listOf(bears, bears, bears), Color.GREEN, Color.WHITE)

        d.submitTargetSelection(d.player2, listOf(seeds)).error shouldBe null
        repeat(2) { d.bothPass() }

        d.state.projectedState.getPower(drubb) shouldBe 6
        d.state.projectedState.getPower(bears) shouldBe 2
    }

    test("ruling: a spell with targets on two creatures can't be chosen, so the trigger has no target") {
        val d = driver()
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val other = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val (seeds, _) = d.drubbInResponseTo("Seeds of Strength", listOf(bears, bears, other), Color.GREEN, Color.WHITE)

        (d.state.pendingDecision is ChooseTargetsDecision) shouldBe false
        d.state.stack shouldBe listOf(seeds)
    }

    test("a spell that targets a player isn't one that targets a creature") {
        val d = driver()
        val (bolt, _) = d.drubbInResponseTo("Lightning Bolt", listOf(d.player2), Color.RED)

        d.state.pendingDecision shouldBe null
        d.state.stack shouldBe listOf(bolt)
    }
})

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.TenebTheHarvester
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Teneb, the Harvester (PLC #163) — on combat damage to a player, pay {2}{B} to put target creature
 * card from any graveyard onto the battlefield under your control. The target is chosen as the
 * trigger goes on the stack, the payment as it resolves.
 */
class TenebTheHarvesterScenarioTest : FunSpec({

    /** Teneb connected and its trigger, on the stack, targets the creature card in the opponent's graveyard. */
    fun targetingOpponentsCard(): Pair<GameTestDriver, EntityId> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + TenebTheHarvester)
        d.initMirrorMatch(deck = Deck.of("Swamp" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val teneb = d.putCreatureOnBattlefield(d.player1, "Teneb, the Harvester")
        d.removeSummoningSickness(teneb)
        d.putCardInGraveyard(d.player1, "Centaur Courser")
        val theirs = d.putCardInGraveyard(d.player2, "Centaur Courser")
        repeat(3) { d.putLandOnBattlefield(d.player1, "Swamp") }

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(teneb), d.player2).error shouldBe null
        var guard = 0
        while (d.state.pendingDecision == null && d.state.stack.isEmpty() && guard++ < 10) d.bothPass()
        d.getLifeTotal(d.player2) shouldBe 14

        d.submitTargetSelection(d.player1, listOf(theirs)).error shouldBe null
        withClue("the payment is not asked for until the trigger resolves") {
            d.state.pendingDecision shouldBe null
            d.state.stack.size shouldBe 1
        }
        d.bothPass()
        return d to theirs
    }

    test("paying puts the opponent's creature card onto the battlefield under your control") {
        val (d, theirs) = targetingOpponentsCard()

        d.submitYesNo(d.player1, true).error shouldBe null
        if (d.state.pendingDecision != null) d.submitManaAutoPayOrDecline(d.player1, true).error shouldBe null

        d.state.getBattlefield() shouldContain theirs
        d.getController(theirs) shouldBe d.player1
        d.state.getGraveyard(d.player2) shouldNotContain theirs
    }

    test("declining the payment leaves the target in its graveyard") {
        val (d, theirs) = targetingOpponentsCard()

        d.submitYesNo(d.player1, false).error shouldBe null

        d.state.pendingDecision shouldBe null
        d.state.getGraveyard(d.player2) shouldContain theirs
    }
})

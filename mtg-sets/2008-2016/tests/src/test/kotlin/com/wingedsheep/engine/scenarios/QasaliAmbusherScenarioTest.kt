package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ala.cards.QasaliAmbusher
import com.wingedsheep.mtg.sets.definitions.m15.cards.AjaniSteadfast
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Qasali Ambusher — if a creature is attacking you and you control a Forest and a Plains, you may cast
 * it without paying its mana cost and as though it had flash; cast during the declare attackers step,
 * it can block.
 */
class QasaliAmbusherScenarioTest : FunSpec({
    fun driver(): GameTestDriver = GameTestDriver().also {
        it.registerCards(TestCards.all + QasaliAmbusher + AjaniSteadfast)
        it.initMirrorMatch(Deck.of("Island" to 40), skipMulligans = true, startingPlayer = 1)
    }
    fun GameTestDriver.castsOf(card: EntityId) =
        legalActions(player1).filter { (it.action as? CastSpell)?.cardId == card }

    /** Player 2 attacks player 1 with a Grizzly Bears; player 1 then holds priority in declare attackers. */
    fun GameTestDriver.attackPlayer1(): EntityId {
        val bears = putCreatureOnBattlefield(player2, "Grizzly Bears")
        removeSummoningSickness(bears)
        passPriorityUntil(Step.DECLARE_ATTACKERS, player2)
        declareAttackers(player2, listOf(bears), player1).error shouldBe null
        passPriority(player2)
        priorityPlayer shouldBe player1
        return bears
    }

    test("cast for free during the attack, it blocks the attacker") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Forest")
        d.putPermanentOnBattlefield(d.player1, "Plains")
        val ambusher = d.putCardInHand(d.player1, "Qasali Ambusher")
        val bears = d.attackPlayer1()

        d.castsOf(ambusher).map { (it.action as CastSpell).alternativeCostType } shouldBe
            listOf(AlternativeCostType.SELF_ALTERNATIVE)
        d.submit(
            CastSpell(d.player1, ambusher, useAlternativeCost = true, alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE)
        ).error shouldBe null
        d.bothPass()
        val onBoard = d.findPermanent(d.player1, "Qasali Ambusher")
        onBoard shouldNotBe null

        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareBlockers(d.player1, mapOf(onBoard!! to listOf(bears))).error shouldBe null
    }

    test("with no creature attacking, it can't be cast that way") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Forest")
        d.putPermanentOnBattlefield(d.player1, "Plains")
        val ambusher = d.putCardInHand(d.player1, "Qasali Ambusher")
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player1)

        d.castsOf(ambusher).filter { it.actionType == "CastWithAlternativeCost" }.shouldBeEmpty()
    }

    test("without a Plains, the attack opens no free cast") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Forest")
        val ambusher = d.putCardInHand(d.player1, "Qasali Ambusher")
        d.attackPlayer1()

        d.castsOf(ambusher).shouldBeEmpty()
    }

    test("a creature attacking only your planeswalker opens no free cast") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Forest")
        d.putPermanentOnBattlefield(d.player1, "Plains")
        val ajani = d.putPermanentOnBattlefield(d.player1, "Ajani Steadfast")
        d.replaceState(d.state.updateEntity(ajani) { c ->
            c.with((c.get<CountersComponent>() ?: CountersComponent()).withAdded(CounterType.LOYALTY, 4))
        })
        val ambusher = d.putCardInHand(d.player1, "Qasali Ambusher")
        val bears = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.removeSummoningSickness(bears)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS, d.player2)
        d.declareAttackers(d.player2, mapOf(bears to ajani)).error shouldBe null
        d.passPriority(d.player2)
        d.priorityPlayer shouldBe d.player1

        d.castsOf(ambusher).shouldBeEmpty()
    }
})

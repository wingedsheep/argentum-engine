package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.shm.cards.TowerAbove
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Tower Above (SHM #131) — the granted "When this creature attacks, target creature blocks it this
 * turn if able." must name the creature that gained it (not the long-gone sorcery) as the creature
 * to be blocked.
 */
class TowerAboveScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(TowerAbove))
        initMirrorMatch(Deck.of("Plains" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.tower(creature: EntityId) {
        val spell = putCardInHand(player1, "Tower Above")
        giveMana(player1, Color.GREEN, 3)
        castSpell(player1, spell, listOf(creature)).error shouldBe null
        bothPass().error shouldBe null
    }

    fun GameTestDriver.attackForcing(attacker: EntityId, blocker: EntityId) {
        removeSummoningSickness(attacker)
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, listOf(attacker), defendingPlayer = player2).error shouldBe null
        submitTargetSelection(player1, listOf(blocker)).error shouldBe null
        bothPass().error shouldBe null
        passPriorityUntil(Step.DECLARE_BLOCKERS)
    }

    test("target creature gets +4/+4, trample and wither until end of turn") {
        val d = driver()
        val courser = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        d.tower(courser)
        d.state.projectedState.getPower(courser) shouldBe 7
        d.state.projectedState.getToughness(courser) shouldBe 7
        d.state.projectedState.hasKeyword(courser, Keyword.TRAMPLE) shouldBe true
        d.state.projectedState.hasKeyword(courser, Keyword.WITHER) shouldBe true
    }

    test("when the creature attacks, the targeted creature must block it") {
        val d = driver()
        val courser = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        val bears = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.tower(courser)
        d.attackForcing(courser, bears)
        d.declareBlockers(d.player2, emptyMap()).outcome shouldNotBe Outcome.Done
        d.declareBlockers(d.player2, mapOf(bears to listOf(courser))).error shouldBe null
    }
})

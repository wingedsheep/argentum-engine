package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ala.cards.ShardingSphinx
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Sharding Sphinx (Shards of Alara) — {4}{U}{U} Artifact Creature — Sphinx 4/4, flying.
 *
 * "Whenever an artifact creature you control deals combat damage to a player, you may create a 1/1
 * blue Thopter artifact creature token with flying."
 *
 * The Sphinx (an artifact creature) and Grizzly Bears (not an artifact) both connect: exactly one
 * trigger, from the Sphinx, and one Thopter.
 */
class ShardingSphinxScenarioTest : FunSpec({

    test("an artifact creature connecting makes a Thopter; a non-artifact creature does not") {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + ShardingSphinx)
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 20)
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)

        val sphinx = driver.putCreatureOnBattlefield(me, "Sharding Sphinx")
        val bears = driver.putCreatureOnBattlefield(me, "Grizzly Bears")
        driver.removeSummoningSickness(sphinx)
        driver.removeSummoningSickness(bears)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(me, listOf(sphinx, bears), opponent)
        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareNoBlockers(opponent)
        driver.passPriorityUntil(Step.COMBAT_DAMAGE)

        driver.getLifeTotal(opponent) shouldBe 14
        driver.stackSize shouldBe 1
        driver.bothPass()

        driver.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        driver.submitYesNo(me, true)
        driver.stackSize shouldBe 0
        driver.pendingDecision shouldBe null

        val thopters = driver.getCreatures(me).filter { driver.getCardName(it) == "Thopter Token" }
        thopters.size shouldBe 1
        val thopter = thopters.single()
        driver.state.projectedState.getPower(thopter) shouldBe 1
        driver.state.projectedState.getToughness(thopter) shouldBe 1
        driver.state.projectedState.hasKeyword(thopter, "FLYING") shouldBe true
    }
})

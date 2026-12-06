package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Eldrazi Conscription (ROE #3) — {8} Kindred Enchantment — Eldrazi Aura.
 *
 * "Enchant creature. Enchanted creature gets +10/+10 and has trample and annihilator 2."
 */
class EldraziConscriptionScenarioTest : ScenarioTestBase() {

    init {
        test("enchanted creature gets +10/+10, trample, and annihilator 2 when it attacks") {
            val game = scenario()
                .withPlayers("Player1", "Opponent")
                .withCardInHand(1, "Eldrazi Conscription")
                .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                .withLandsOnBattlefield(1, "Forest", 8)
                .withCardOnBattlefield(2, "Hill Giant", summoningSickness = false)
                .withLandsOnBattlefield(2, "Mountain", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Eldrazi Conscription", bears).error shouldBe null
            game.resolveStack()

            val projected = game.state.projectedState
            withClue("enchanted creature gets +10/+10 and trample") {
                projected.getPower(bears) shouldBe 12
                projected.getToughness(bears) shouldBe 12
                projected.hasKeyword(bears, Keyword.TRAMPLE) shouldBe true
            }

            val giant = game.findPermanent("Hill Giant")!!
            val mountain = game.findPermanents("Mountain").first()

            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()

            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            withClue("the defending player chooses") { decision.playerId shouldBe game.player2Id }
            withClue("any permanent is a legal sacrifice") { decision.options.size shouldBe 3 }

            game.selectCards(listOf(giant, mountain)).error shouldBe null
            game.resolveStack()

            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.findPermanents("Mountain").size shouldBe 1
        }
    }
}

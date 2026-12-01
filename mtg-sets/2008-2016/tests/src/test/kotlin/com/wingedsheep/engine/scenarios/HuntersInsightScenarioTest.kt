package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Hunter's Insight (M12 #180) — {2}{G} Instant.
 *
 *   Choose target creature you control. Whenever that creature deals combat damage to a player or
 *   planeswalker this turn, draw that many cards.
 *
 * Proves the delayed trigger reads "that many" off the combat damage it saw, fires for damage to a
 * planeswalker as well as a player, and stays quiet when the creature only damages a blocker.
 */
class HuntersInsightScenarioTest : ScenarioTestBase() {

    private fun board(builder: ScenarioBuilder.() -> Unit = {}) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInHand(1, "Hunter's Insight")
        .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
        .withLandsOnBattlefield(1, "Forest", 3)
        .apply { repeat(5) { withCardInLibrary(1, "Forest") } }
        .withCardInLibrary(2, "Forest")
        .apply(builder)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    init {
        context("Hunter's Insight") {

            test("combat damage to a player draws that many cards") {
                val game = board()
                val bears = game.findPermanent("Grizzly Bears")!!

                game.castSpell(1, "Hunter's Insight", bears).error shouldBe null
                game.resolveStack()
                val handBefore = game.handSize(1)

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareNoBlockers().error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 18
                withClue("2 combat damage draws 2 cards") {
                    game.handSize(1) shouldBe handBefore + 2
                }
            }

            test("combat damage to a planeswalker also draws that many cards") {
                val game = board { withCardOnBattlefield(2, "Jace Beleren") }
                val bears = game.findPermanent("Grizzly Bears")!!

                game.castSpell(1, "Hunter's Insight", bears).error shouldBe null
                game.resolveStack()
                val handBefore = game.handSize(1)

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackersWithPermanentTargets(
                    permanentAttackers = mapOf("Grizzly Bears" to "Jace Beleren"),
                ).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareNoBlockers().error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
                game.resolveStack()

                game.getLifeTotal(2) shouldBe 20
                withClue("2 combat damage to Jace draws 2 cards") {
                    game.handSize(1) shouldBe handBefore + 2
                }
            }

            test("combat damage only to a blocking creature draws nothing") {
                val game = board { withCardOnBattlefield(2, "Hill Giant") }
                val bears = game.findPermanent("Grizzly Bears")!!

                game.castSpell(1, "Hunter's Insight", bears).error shouldBe null
                game.resolveStack()
                val handBefore = game.handSize(1)

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

                game.getLifeTotal(2) shouldBe 20
                game.handSize(1) shouldBe handBefore
            }
        }
    }
}

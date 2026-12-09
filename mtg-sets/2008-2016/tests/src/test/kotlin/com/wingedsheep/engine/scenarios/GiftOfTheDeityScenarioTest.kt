package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Gift of the Deity (EVE #122) - {4}{B/G} Enchantment — Aura.
 *
 * "Enchant creature
 *  As long as enchanted creature is black, it gets +1/+1 and has deathtouch.
 *  As long as enchanted creature is green, it gets +1/+1 and all creatures able to block it do so."
 *
 * The green clause is a colour-gated lure: it must bind blockers only while the enchanted
 * creature is green.
 */
class GiftOfTheDeityScenarioTest : ScenarioTestBase() {

    init {
        context("Gift of the Deity") {
            test("on a green creature: +1/+1, no deathtouch, and every able defender must block it") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardAttachedTo(1, "Gift of the Deity", "Grizzly Bears")
                    .withCardOnBattlefield(2, "Savannah Lions")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                game.state.projectedState.getPower(bears) shouldBe 3
                game.state.projectedState.getToughness(bears) shouldBe 3
                game.state.projectedState.hasKeyword(bears, Keyword.DEATHTOUCH) shouldBe false

                game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
                game.advanceToPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)

                withClue("No blocks is illegal while defenders are able to block the green enchanted creature") {
                    game.declareNoBlockers().outcome shouldNotBe Outcome.Done
                }
                withClue("All able creatures blocking it is legal") {
                    game.declareBlockers(
                        mapOf(
                            "Savannah Lions" to listOf("Grizzly Bears"),
                            "Hill Giant" to listOf("Grizzly Bears"),
                        )
                    ).outcome shouldBe Outcome.Done
                }
            }

            test("on a black creature: +1/+1 and deathtouch, but no block requirement") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Walking Corpse")
                    .withCardAttachedTo(1, "Gift of the Deity", "Walking Corpse")
                    .withCardOnBattlefield(2, "Savannah Lions")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val corpse = game.findPermanent("Walking Corpse")!!
                game.state.projectedState.getPower(corpse) shouldBe 3
                game.state.projectedState.getToughness(corpse) shouldBe 3
                game.state.projectedState.hasKeyword(corpse, Keyword.DEATHTOUCH) shouldBe true

                game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Walking Corpse" to 2)).error shouldBe null
                game.advanceToPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)

                withClue("The lure clause is off for a non-green creature, so not blocking is legal") {
                    game.declareNoBlockers().outcome shouldBe Outcome.Done
                }
            }
        }
    }
}

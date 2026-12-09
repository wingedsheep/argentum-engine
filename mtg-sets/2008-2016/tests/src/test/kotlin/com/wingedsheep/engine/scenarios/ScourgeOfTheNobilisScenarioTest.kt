package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

/**
 * Scourge of the Nobilis (EVE #146) - {2}{R/W} Enchantment — Aura.
 *
 * "Enchant creature
 *  As long as enchanted creature is red, it gets +1/+1 and has "{R/W}: This creature gets +1/+0 until end of turn."
 *  As long as enchanted creature is white, it gets +1/+1 and has lifelink."
 *
 * The load-bearing piece is the colour-gated granted activated ability: it must be activatable
 * on a red creature and absent from any creature that isn't red.
 */
class ScourgeOfTheNobilisScenarioTest : ScenarioTestBase() {

    init {
        context("Scourge of the Nobilis") {
            test("on a red creature: +1/+1, no lifelink, and the granted {R/W} pump works") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Hill Giant")
                    .withCardAttachedTo(1, "Scourge of the Nobilis", "Hill Giant")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val giant = game.findPermanent("Hill Giant")!!
                game.state.projectedState.getPower(giant) shouldBe 4
                game.state.projectedState.getToughness(giant) shouldBe 4
                game.state.projectedState.hasKeyword(giant, Keyword.LIFELINK) shouldBe false

                val granted = game.getLegalActions(1)
                    .mapNotNull { it.action as? ActivateAbility }
                    .first { it.sourceId == giant }
                game.execute(ActivateAbility(game.player1Id, giant, granted.abilityId)).error shouldBe null
                if (game.hasPendingDecision()) game.submitManaSourcesAutoPay()
                game.resolveStack()

                withClue("The granted ability gave the enchanted creature +1/+0") {
                    game.state.projectedState.getPower(giant) shouldBe 5
                    game.state.projectedState.getToughness(giant) shouldBe 4
                }
            }

            test("on a white creature: +1/+1 and lifelink, but no granted activated ability") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Savannah Lions")
                    .withCardAttachedTo(1, "Scourge of the Nobilis", "Savannah Lions")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val lions = game.findPermanent("Savannah Lions")!!
                // The test registry's Savannah Lions is a 1/1 fixture.
                game.state.projectedState.getPower(lions) shouldBe 2
                game.state.projectedState.getToughness(lions) shouldBe 2
                game.state.projectedState.hasKeyword(lions, Keyword.LIFELINK) shouldBe true

                withClue("A non-red enchanted creature does not have the {R/W} ability") {
                    game.getLegalActions(1)
                        .mapNotNull { it.action as? ActivateAbility }
                        .filter { it.sourceId == lions }
                        .shouldBeEmpty()
                }
            }

            test("on a creature that is neither red nor white: no bonus at all") {
                val game = scenario()
                    .withPlayers("Player", "Opponent")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withCardAttachedTo(1, "Scourge of the Nobilis", "Grizzly Bears")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val bears = game.findPermanent("Grizzly Bears")!!
                game.state.projectedState.getPower(bears) shouldBe 2
                game.state.projectedState.getToughness(bears) shouldBe 2
                game.state.projectedState.hasKeyword(bears, Keyword.LIFELINK) shouldBe false
                game.getLegalActions(1)
                    .mapNotNull { it.action as? ActivateAbility }
                    .filter { it.sourceId == bears }
                    .shouldBeEmpty()
            }
        }
    }
}

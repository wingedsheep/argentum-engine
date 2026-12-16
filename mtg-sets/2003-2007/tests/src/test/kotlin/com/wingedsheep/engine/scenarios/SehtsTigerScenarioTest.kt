package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.state.components.player.PlayerProtectionComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ProtectionScope
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Seht's Tiger (FUT #31) — {2}{W}{W} 3/3 Flash.
 * "When this creature enters, you gain protection from the color of your choice until end of turn."
 *
 * The first card to put the chosen-color *player* grant on an enters trigger: flashed in on the
 * opponent's turn in response to a red burn spell aimed at its controller, the trigger resolves
 * first, the controller picks red, and the burn spell's only target is now illegal.
 */
class SehtsTigerScenarioTest : ScenarioTestBase() {

    init {
        context("Seht's Tiger") {

            test("flashed in response to a red burn spell, it protects its controller from that spell") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Seht's Tiger")
                    .withLandsOnBattlefield(1, "Plains", 4)
                    .withCardInHand(2, "Shock")
                    .withLandsOnBattlefield(2, "Mountain", 1)
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpellTargetingPlayer(2, "Shock", 1).error shouldBe null
                game.passPriority().error shouldBe null

                withClue("Flash lets Player1 cast the Tiger on the opponent's turn with Shock on the stack") {
                    game.castSpell(1, "Seht's Tiger").error shouldBe null
                }
                game.resolveStack()

                val decision = game.getPendingDecision()
                decision.shouldBeInstanceOf<ChooseColorDecision>()
                game.submitDecision(ColorChosenResponse(decision.id, Color.RED))

                withClue("The controller now has protection from red, and only red") {
                    game.state.getEntity(game.player1Id)?.get<PlayerProtectionComponent>()?.scopes shouldBe
                        listOf(ProtectionScope.Color(Color.RED))
                }

                game.resolveStack()

                withClue("Shock lost its only target and dealt no damage") {
                    game.getLifeTotal(1) shouldBe 20
                    game.isInGraveyard(2, "Shock") shouldBe true
                }
                game.isOnBattlefield("Seht's Tiger") shouldBe true
            }

            test("the protection ends with the turn") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardInHand(1, "Seht's Tiger")
                    .withLandsOnBattlefield(1, "Plains", 4)
                    .withCardInLibrary(1, "Plains")
                    .withCardInLibrary(2, "Plains")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpell(1, "Seht's Tiger").error shouldBe null
                game.resolveStack()

                val decision = game.getPendingDecision()
                decision.shouldBeInstanceOf<ChooseColorDecision>()
                game.submitDecision(ColorChosenResponse(decision.id, Color.BLACK))

                game.state.getEntity(game.player1Id)?.get<PlayerProtectionComponent>()?.scopes shouldBe
                    listOf(ProtectionScope.Color(Color.BLACK))

                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)

                withClue("Until-end-of-turn protection is gone on the next turn") {
                    (game.state.getEntity(game.player1Id)?.get<PlayerProtectionComponent>()?.scopes ?: emptyList()) shouldBe
                        emptyList()
                }
            }
        }
    }
}

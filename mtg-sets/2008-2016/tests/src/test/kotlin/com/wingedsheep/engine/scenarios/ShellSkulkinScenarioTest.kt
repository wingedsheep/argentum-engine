package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.ShellSkulkin
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Shell Skulkin (EVE #173) — {4} Artifact Creature — Scarecrow 3/2.
 *
 *   {3}: Target blue creature gains shroud until end of turn.
 */
class ShellSkulkinScenarioTest : ScenarioTestBase() {

    private val abilityId = ShellSkulkin.activatedAbilities.first().id

    init {
        test("a blue creature gains shroud until end of turn") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Shell Skulkin")
                .withCardOnBattlefield(1, "Wind Drake")
                .withLandsOnBattlefield(1, "Island", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val drake = game.findPermanent("Wind Drake")!!
            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Shell Skulkin")!!,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Permanent(drake)),
                )
            ).error shouldBe null
            game.resolveStack()

            withClue("Wind Drake has shroud") {
                game.state.projectedState.hasKeyword(drake, Keyword.SHROUD) shouldBe true
            }
        }

        test("a non-blue creature can't be targeted") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Shell Skulkin")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Island", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Shell Skulkin")!!,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!)),
                )
            ).error shouldNotBe null
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.Talonrend
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Talonrend (EVE #30) — {4}{U} Creature — Elemental 0/5.
 *
 *   Flying
 *   {U/R}: This creature gets +1/-1 until end of turn.
 */
class TalonrendScenarioTest : ScenarioTestBase() {

    private val pumpId = Talonrend.activatedAbilities.first().id

    init {
        test("each activation stacks +1/-1, paid with either hybrid colour") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Talonrend")
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val talonrend = game.findPermanent("Talonrend")!!
            repeat(2) {
                game.execute(
                    ActivateAbility(playerId = game.player1Id, sourceId = talonrend, abilityId = pumpId)
                ).error shouldBe null
                game.resolveStack()
            }

            game.state.projectedState.getPower(talonrend) shouldBe 2
            game.state.projectedState.getToughness(talonrend) shouldBe 3
        }
    }
}

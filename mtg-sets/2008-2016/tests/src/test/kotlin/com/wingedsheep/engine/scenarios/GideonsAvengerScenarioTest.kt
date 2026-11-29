package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Gideon's Avenger (M12 #17) — {1}{W}{W} Creature — Human Soldier 2/2.
 *
 *   Whenever a creature an opponent controls becomes tapped, put a +1/+1 counter on this creature.
 */
class GideonsAvengerScenarioTest : ScenarioTestBase() {
    init {
        context("Gideon's Avenger") {

            test("an opponent's creature tapping to attack gives it a +1/+1 counter") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Gideon's Avenger")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val avenger = game.findPermanent("Gideon's Avenger")!!

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Grizzly Bears" to 1)).error shouldBe null
                game.resolveStack()

                game.state.projectedState.getPower(avenger) shouldBe 3
                game.state.projectedState.getToughness(avenger) shouldBe 3
            }

            test("its controller's own creatures tapping do not trigger it") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Gideon's Avenger")
                    .withCardOnBattlefield(1, "Grizzly Bears")
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                val avenger = game.findPermanent("Gideon's Avenger")!!

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
                game.resolveStack()

                game.state.projectedState.getPower(avenger) shouldBe 2
            }
        }
    }
}

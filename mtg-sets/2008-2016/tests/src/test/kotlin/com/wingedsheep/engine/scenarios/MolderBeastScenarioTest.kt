package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Molder Beast (SOM #125, {4}{G}, Creature — Beast 5/3).
 *
 *   Trample
 *   Whenever an artifact is put into a graveyard from the battlefield, this creature gets +2/+0
 *   until end of turn.
 */
class MolderBeastScenarioTest : ScenarioTestBase() {
    init {
        test("an artifact going to the graveyard from the battlefield gives it +2/+0") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Molder Beast")
                .withCardOnBattlefield(2, "Bottle Gnomes")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val beast = game.findPermanent("Molder Beast")!!
            game.state.projectedState.getPower(beast) shouldBe 5

            val gnomesAbility = cardRegistry.getCard("Bottle Gnomes")!!.script.activatedAbilities.single().id
            game.execute(ActivateAbility(game.player2Id, game.findPermanent("Bottle Gnomes")!!, gnomesAbility))
                .error shouldBe null
            game.resolveStack()

            game.state.projectedState.getPower(beast) shouldBe 7
            game.state.projectedState.getToughness(beast) shouldBe 3
        }
    }
}

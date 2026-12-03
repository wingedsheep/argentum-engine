package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Vedalken Infuser (MBS #37) — {3}{U} Creature — Vedalken Wizard, 1/4.
 *
 * "At the beginning of your upkeep, you may put a charge counter on target artifact."
 */
class VedalkenInfuserScenarioTest : ScenarioTestBase() {
    init {
        test("puts a charge counter on the targeted artifact at the beginning of your upkeep") {
            var builder = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Vedalken Infuser")
                .withCardOnBattlefield(1, "Titan Forge")
                .withActivePlayer(1)
                .inPhase(Phase.BEGINNING, Step.UNTAP)
            repeat(5) { builder = builder.withCardInLibrary(1, "Island") }
            repeat(5) { builder = builder.withCardInLibrary(2, "Island") }
            val game = builder.build()
            val forge = game.findPermanent("Titan Forge")!!

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            if (game.getPendingDecision() is ChooseTargetsDecision) game.selectTargets(listOf(forge))
            game.resolveStack()
            if (game.getPendingDecision() is YesNoDecision) game.answerYesNo(true)
            game.resolveStack()

            game.state.getEntity(forge)!!.get<CountersComponent>()?.getCount(CounterType.CHARGE) shouldBe 1
        }
    }
}

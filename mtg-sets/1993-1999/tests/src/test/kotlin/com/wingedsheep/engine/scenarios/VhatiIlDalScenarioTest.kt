package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Vhati il-Dal (TMP #274) — "{T}: Until end of turn, target creature has base power 1 or base
 * toughness 1." The choice is made as the ability resolves, not when it is activated.
 */
class VhatiIlDalScenarioTest : ScenarioTestBase() {

    /** Activates Vhati targeting a 6/4 Craw Wurm, then answers the choice raised on resolution. */
    private fun wurmStatsAfterChoosing(label: String): Pair<Int?, Int?> {
        val game = scenario()
            .withPlayers("Alice", "Bob")
            .withCardOnBattlefield(1, "Vhati il-Dal")
            .withCardOnBattlefield(2, "Craw Wurm")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        val wurm = game.findPermanent("Craw Wurm")!!
        val ability = cardRegistry.getCard("Vhati il-Dal")!!.activatedAbilities.single()
        game.execute(
            ActivateAbility(
                game.player1Id, game.findPermanent("Vhati il-Dal")!!, ability.id,
                targets = listOf(ChosenTarget.Permanent(wurm))
            )
        ).error shouldBe null
        game.getPendingDecision() shouldBe null

        game.resolveStack()
        val choice = game.getPendingDecision().shouldBeInstanceOf<ChooseOptionDecision>()
        choice.playerId shouldBe game.player1Id
        game.submitDecision(OptionChosenResponse(choice.id, choice.options.indexOf(label))).error shouldBe null
        return game.state.projectedState.getPower(wurm) to game.state.projectedState.getToughness(wurm)
    }

    init {
        test("choosing power leaves toughness alone") {
            wurmStatsAfterChoosing("Base power 1") shouldBe (1 to 4)
        }

        test("choosing toughness leaves power alone") {
            wurmStatsAfterChoosing("Base toughness 1") shouldBe (6 to 1)
        }
    }
}

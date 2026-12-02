package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.view.LegalActionInfo
import com.wingedsheep.engine.legalactions.MeaningfulActionFilter
import com.wingedsheep.engine.view.asPriorityAction
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Figure of Fable (ECL #224). Its second and third abilities may be activated in any form and check
 * its creature types only on resolution, so the player is warned rather than stopped.
 */
class FigureOfFableScenarioTest : ScenarioTestBase() {

    private val name = "Figure of Fable"

    private fun newGame() = scenario()
        .withPlayers("Player1", "Player2")
        .withCardOnBattlefield(1, name)
        .withLandsOnBattlefield(1, "Forest", 7)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.ability(index: Int): LegalActionInfo {
        val abilityId = cardRegistry.getCard(name)!!.activatedAbilities[index].id
        return getLegalActions(1).single { (it.action as? ActivateAbility)?.abilityId == abilityId }
    }

    private fun TestGame.activate(index: Int) {
        execute(ability(index).action).error shouldBe null
    }

    init {
        test("warns that an ability does nothing until the creature has the type it asks for") {
            val game = newGame()
            game.ability(0).inertReason shouldBe null
            game.ability(1).inertReason shouldBe "Does nothing right now: this isn't a Scout"
            game.ability(2).inertReason shouldBe "Does nothing right now: this isn't a Soldier"
            MeaningfulActionFilter.isMeaningful(game.ability(1).asPriorityAction()) shouldBe false

            game.activate(0)
            game.resolveStack()
            game.ability(1).inertReason shouldBe null
            game.ability(2).inertReason shouldBe "Does nothing right now: this isn't a Soldier"
            MeaningfulActionFilter.isMeaningful(game.ability(1).asPriorityAction()) shouldBe true
        }

        test("the warned ability is still legal, and does nothing") {
            val game = newGame()
            game.activate(1)
            game.resolveStack()
            val figure = game.findPermanent(name)!!
            game.state.projectedState.getSubtypes(figure) shouldBe setOf("Kithkin")
        }

        test("becoming a Scout in response makes the early Soldier activation work") {
            val game = newGame()
            game.activate(1)
            game.activate(0)
            game.resolveStack()
            val figure = game.findPermanent(name)!!
            game.state.projectedState.getSubtypes(figure) shouldBe setOf("Kithkin", "Soldier")
            game.state.projectedState.getPower(figure) shouldBe 4
        }
    }
}

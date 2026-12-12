package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Llanowar Augur — The pump lasts into combat because the turn is yours. */
class LlanowarAugurScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(player: EntityId, index: Int, vararg targets: ChosenTarget) = execute(
        ActivateAbility(
            player, findPermanent("Llanowar Augur")!!,
            cardRegistry.getCard("Llanowar Augur")!!.activatedAbilities[index].id, targets.toList()
        )
    )

    init {
        test("sacrificed in your upkeep, the target gets +3/+3 and trample") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Llanowar Augur")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.activate(game.player1Id, 0, ChosenTarget.Permanent(bears)).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Llanowar Augur") shouldBe true
            game.state.projectedState.getPower(bears) shouldBe 5
            game.state.projectedState.getToughness(bears) shouldBe 5
            game.state.projectedState.hasKeyword(bears, Keyword.TRAMPLE) shouldBe true
        }

        test("it can only be activated during your own upkeep") {
            for ((active, upkeep) in listOf(1 to false, 2 to true)) {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Llanowar Augur")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(active)
                    .withPriorityPlayer(1)
                    .inPhase(if (upkeep) Phase.BEGINNING else Phase.PRECOMBAT_MAIN, if (upkeep) Step.UPKEEP else Step.PRECOMBAT_MAIN)
                    .build()
                game.activate(game.player1Id, 0, ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!)).error shouldNotBe null
                game.isOnBattlefield("Llanowar Augur") shouldBe true
            }
        }
    }
}

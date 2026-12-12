package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Flowstone Embrace — The Aura taps itself to pump or kill the creature it enchants. */
class FlowstoneEmbraceScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(player: EntityId, index: Int, vararg targets: ChosenTarget) = execute(
        ActivateAbility(
            player, findPermanent("Flowstone Embrace")!!,
            cardRegistry.getCard("Flowstone Embrace")!!.activatedAbilities[index].id, targets.toList()
        )
    )

    init {
        test("tapping the Aura kills a 2/2 it enchants") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(1, "Flowstone Embrace", "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.activate(game.player1Id, 0).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Grizzly Bears") shouldBe true
        }

        test("a 3/3 becomes 5/1, and only the Aura is tapped") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardAttachedTo(1, "Flowstone Embrace", "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val giant = game.findPermanent("Hill Giant")!!
            game.activate(game.player1Id, 0).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(giant) shouldBe 5
            game.state.projectedState.getToughness(giant) shouldBe 1
            game.state.getEntity(giant)?.has<TappedComponent>() shouldBe false
            game.activate(game.player1Id, 0).error shouldNotBe null
        }
    }
}

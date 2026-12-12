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

/** Second Wind — The Aura's own {T} pays, so it does one of the two each turn. */
class SecondWindScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(player: EntityId, index: Int, vararg targets: ChosenTarget) = execute(
        ActivateAbility(
            player, findPermanent("Second Wind")!!,
            cardRegistry.getCard("Second Wind")!!.activatedAbilities[index].id, targets.toList()
        )
    )

    init {
        test("it taps the enchanted creature, then is spent") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(1, "Second Wind", "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.activate(game.player1Id, 0).error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.findPermanent("Grizzly Bears")!!)?.has<TappedComponent>() shouldBe true
            game.activate(game.player1Id, 1).error shouldNotBe null
        }

        test("it untaps the enchanted creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
                .withCardAttachedTo(1, "Second Wind", "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.activate(game.player1Id, 1).error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.findPermanent("Grizzly Bears")!!)?.has<TappedComponent>() shouldBe false
        }
    }
}

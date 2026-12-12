package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Augur il-Vec — The life gain is bought with the creature and only in your own upkeep. */
class AugurIlVecScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(player: EntityId, index: Int, vararg targets: ChosenTarget) = execute(
        ActivateAbility(
            player, findPermanent("Augur il-Vec")!!,
            cardRegistry.getCard("Augur il-Vec")!!.activatedAbilities[index].id, targets.toList()
        )
    )

    init {
        test("sacrificed in your upkeep, it gains 4 life") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Augur il-Vec")
                .withActivePlayer(1)
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()
            game.activate(game.player1Id, 0).error shouldBe null
            game.isInGraveyard(1, "Augur il-Vec") shouldBe true
            game.resolveStack()
            game.getLifeTotal(1) shouldBe 24
        }

        test("it can only be activated during your own upkeep") {
            for ((active, upkeep) in listOf(1 to false, 2 to true)) {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Augur il-Vec")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(active)
                    .withPriorityPlayer(1)
                    .inPhase(if (upkeep) Phase.BEGINNING else Phase.PRECOMBAT_MAIN, if (upkeep) Step.UPKEEP else Step.PRECOMBAT_MAIN)
                    .build()
                game.activate(game.player1Id, 0).error shouldNotBe null
                game.isOnBattlefield("Augur il-Vec") shouldBe true
            }
        }
    }
}

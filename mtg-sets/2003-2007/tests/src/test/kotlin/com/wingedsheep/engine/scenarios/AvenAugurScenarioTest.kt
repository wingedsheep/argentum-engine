package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Aven Augur — "Up to two" targets: two, one or none. */
class AvenAugurScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(player: EntityId, index: Int, vararg targets: ChosenTarget) = execute(
        ActivateAbility(
            player, findPermanent("Aven Augur")!!,
            cardRegistry.getCard("Aven Augur")!!.activatedAbilities[index].id, targets.toList()
        )
    )

    init {
        test("two creatures go back to their own owners' hands") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Aven Augur")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()
            game.activate(
                game.player1Id, 0,
                ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!),
                ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!)
            ).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Hill Giant") shouldBe true
            game.isInHand(2, "Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Aven Augur") shouldBe true
        }

        test("it can be activated with a single target") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Aven Augur")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()
            game.activate(game.player1Id, 0, ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
            game.resolveStack()
            game.isInHand(2, "Grizzly Bears") shouldBe true
        }

        test("it can only be activated during your own upkeep") {
            for ((active, upkeep) in listOf(1 to false, 2 to true)) {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Aven Augur")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(active)
                    .withPriorityPlayer(1)
                    .inPhase(if (upkeep) Phase.BEGINNING else Phase.PRECOMBAT_MAIN, if (upkeep) Step.UPKEEP else Step.PRECOMBAT_MAIN)
                    .build()
                game.activate(game.player1Id, 0, ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!)).error shouldNotBe null
                game.isOnBattlefield("Aven Augur") shouldBe true
            }
        }
    }
}

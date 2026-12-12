package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Emberwilde Augur — Player or planeswalker only, and only in your own upkeep. */
class EmberwildeAugurScenarioTest : ScenarioTestBase() {

    private fun TestGame.activate(player: EntityId, index: Int, vararg targets: ChosenTarget) = execute(
        ActivateAbility(
            player, findPermanent("Emberwilde Augur")!!,
            cardRegistry.getCard("Emberwilde Augur")!!.activatedAbilities[index].id, targets.toList()
        )
    )

    init {
        test("sacrificed in your upkeep, it deals 3 damage to the target player") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Emberwilde Augur")
                .withActivePlayer(1)
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()
            game.activate(game.player1Id, 0, ChosenTarget.Player(game.player2Id)).error shouldBe null
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 17
            game.isInGraveyard(1, "Emberwilde Augur") shouldBe true
        }

        test("a creature is not a legal target") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Emberwilde Augur")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withActivePlayer(1)
                .inPhase(Phase.BEGINNING, Step.UPKEEP)
                .build()
            game.activate(game.player1Id, 0, ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!)).error shouldNotBe null
        }

        test("it can only be activated during your own upkeep") {
            for ((active, upkeep) in listOf(1 to false, 2 to true)) {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(1, "Emberwilde Augur")
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withActivePlayer(active)
                    .withPriorityPlayer(1)
                    .inPhase(if (upkeep) Phase.BEGINNING else Phase.PRECOMBAT_MAIN, if (upkeep) Step.UPKEEP else Step.PRECOMBAT_MAIN)
                    .build()
                game.activate(game.player1Id, 0, ChosenTarget.Player(game.player2Id)).error shouldNotBe null
                game.isOnBattlefield("Emberwilde Augur") shouldBe true
            }
        }
    }
}

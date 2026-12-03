package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Furnace Celebration (SOM #90, {1}{R}{R}, Enchantment).
 *
 *   Whenever you sacrifice another permanent, you may pay {2}. If you do, this enchantment deals
 *   2 damage to any target.
 */
class FurnaceCelebrationScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardOnBattlefield(1, "Furnace Celebration")
        .withCardOnBattlefield(1, "Bottle Gnomes")
        .withLandsOnBattlefield(1, "Mountain", 2)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private val gnomesAbility = cardRegistry.getCard("Bottle Gnomes")!!.script.activatedAbilities.single().id

    private fun TestGame.sacrificeGnomes() {
        execute(ActivateAbility(player1Id, findPermanent("Bottle Gnomes")!!, gnomesAbility)).error shouldBe null
        withClue("sacrificing another permanent triggers it, choosing a target") {
            (getPendingDecision() is ChooseTargetsDecision) shouldBe true
        }
        selectTargets(listOf(player2Id)).error shouldBe null
        resolveStack()
    }

    init {
        test("paying {2} after a sacrifice deals 2 damage to any target") {
            val game = board()
            game.sacrificeGnomes()

            withClue("the may-pay {2} is offered on resolution") { game.hasPendingDecision() shouldBe true }
            game.answerYesNo(true)
            game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 18
            game.getLifeTotal(1) shouldBe 23
        }

        test("declining the payment deals no damage") {
            val game = board()
            game.sacrificeGnomes()

            game.answerYesNo(false)
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 20
        }
    }
}

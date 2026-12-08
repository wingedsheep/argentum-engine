package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Empyrial Archangel — "All damage that would be dealt to you is dealt to this creature instead."
 * Combat and noncombat damage aimed at its controller land on the Archangel; the player's life
 * total doesn't move.
 */
class EmpyrialArchangelScenarioTest : ScenarioTestBase() {

    private fun TestGame.damageOnArchangel(): Int =
        state.getEntity(findPermanent("Empyrial Archangel")!!)?.get<DamageComponent>()?.amount ?: 0

    init {
        context("Empyrial Archangel") {

            test("unblocked combat damage to you is dealt to the Archangel instead") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Empyrial Archangel")
                    .withCardOnBattlefield(2, "Hill Giant")
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Hill Giant" to 1)).error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
                game.declareNoBlockers().error shouldBe null
                game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

                withClue("the Hill Giant's 3 damage never reached the player") {
                    game.getLifeTotal(1) shouldBe 20
                }
                withClue("it landed on the Archangel instead") {
                    game.damageOnArchangel() shouldBe 3
                }
            }

            test("a burn spell aimed at you is dealt to the Archangel instead") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Empyrial Archangel")
                    .withCardInHand(2, "Lightning Bolt")
                    .withLandsOnBattlefield(2, "Mountain", 1)
                    .withActivePlayer(2)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()

                game.castSpellTargetingPlayer(2, "Lightning Bolt", 1).error shouldBe null
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 20
                game.damageOnArchangel() shouldBe 3
            }
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step

import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Tangle Hulk (MBS #139) — {5} Artifact Creature — Phyrexian Beast, 5/3.
 *
 * "{2}{G}: Regenerate this creature."
 */
class TangleHulkScenarioTest : ScenarioTestBase() {
    init {
        val regenId = cardRegistry.getCard("Tangle Hulk")!!.script.activatedAbilities.single().id

        test("regenerating it lets it survive Murder") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Tangle Hulk")
                .withCardInHand(1, "Murder")
                .withLandsOnBattlefield(1, "Swamp", 5)
                .withLandsOnBattlefield(1, "Forest", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val creature = game.findPermanent("Tangle Hulk")!!

            val regen = game.execute(ActivateAbility(game.player1Id, creature, regenId))
            withClue("regenerate should activate: ${regen.error}") { regen.error shouldBe null }
            game.resolveStack()

            val murder = game.castSpell(1, "Murder", creature)
            withClue("Murder should cast: ${murder.error}") { murder.error shouldBe null }
            game.resolveStack()

            withClue("the shield replaces the destruction") { game.isOnBattlefield("Tangle Hulk") shouldBe true }
        }

    }
}

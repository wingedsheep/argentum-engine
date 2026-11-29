package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Heretic's Punishment (ISD #147) — "{3}{R}: Choose any target, then mill three cards. This
 * enchantment deals damage to that permanent or player equal to the greatest mana value among the
 * milled cards." The damage is the *greatest* single mana value, not the sum, and an empty library
 * mills nothing for 0 damage.
 */
class HereticsPunishmentScenarioTest : ScenarioTestBase() {
    init {
        val abilityId = cardRegistry.getCard("Heretic's Punishment")!!.script.activatedAbilities[0].id

        test("deals damage to a player equal to the greatest mana value milled, not the sum") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Heretic's Punishment")
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardInLibrary(1, "Hill Giant") // MV 4
                .withCardInLibrary(1, "Grizzly Bears") // MV 2
                .withCardInLibrary(1, "Mountain") // MV 0
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val source = game.findPermanent("Heretic's Punishment")!!

            val result = game.execute(
                ActivateAbility(game.player1Id, source, abilityId, targets = listOf(ChosenTarget.Player(game.player2Id)))
            )
            withClue("activation: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            withClue("all three cards are milled") { game.graveyardSize(1) shouldBe 3 }
            withClue("4 damage from Hill Giant's mana value") { game.getLifeTotal(2) shouldBe 16 }
        }

        test("deals damage to a creature; an empty library deals none") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Heretic's Punishment")
                .withLandsOnBattlefield(1, "Mountain", 8)
                .withCardInLibrary(1, "Grizzly Bears") // MV 2
                .withCardInLibrary(1, "Grizzly Bears") // MV 2
                .withCardInLibrary(1, "Grizzly Bears") // MV 2
                .withCardOnBattlefield(2, "Hill Giant") // 3/3
                .withActivePlayer(1)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val source = game.findPermanent("Heretic's Punishment")!!
            val giant = game.findPermanent("Hill Giant")!!

            val first = game.execute(
                ActivateAbility(game.player1Id, source, abilityId, targets = listOf(ChosenTarget.Permanent(giant)))
            )
            withClue("first activation: ${first.error}") { first.error shouldBe null }
            game.resolveStack()
            withClue("2 damage leaves the 3/3 alive") { game.isOnBattlefield("Hill Giant") shouldBe true }

            val second = game.execute(
                ActivateAbility(game.player1Id, source, abilityId, targets = listOf(ChosenTarget.Player(game.player2Id)))
            )
            withClue("second activation: ${second.error}") { second.error shouldBe null }
            game.resolveStack()
            withClue("nothing left to mill, so 0 damage") { game.getLifeTotal(2) shouldBe 20 }
        }
    }
}

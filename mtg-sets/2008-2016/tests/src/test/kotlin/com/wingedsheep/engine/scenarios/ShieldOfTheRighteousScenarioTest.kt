package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Shield of the Righteous — "Whenever equipped creature blocks a creature, that creature doesn't
 * untap during its controller's next untap step." One trigger per blocked attacker, aimed at that
 * attacker; a different blocker of the Shield's controller never triggers it.
 */
class ShieldOfTheRighteousScenarioTest : ScenarioTestBase() {
    private fun TestGame.doesntUntap(name: String): Boolean =
        state.projectedState.hasKeyword(findPermanent(name)!!, AbilityFlag.DOESNT_UNTAP)

    private fun TestGame.tapped(name: String): Boolean =
        state.getEntity(findPermanent(name)!!)?.has<TappedComponent>() == true

    init {
        test("the blocked attacker stays tapped through its controller's next untap step") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardAttachedTo(2, "Shield of the Righteous", "Grizzly Bears")
                .apply { repeat(8) { withCardInLibrary(1, "Plains") } }
                .apply { repeat(8) { withCardInLibrary(2, "Island") } }
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Hill Giant"))).error shouldBe null
            game.state.stack.size shouldBe 1
            game.resolveStack()
            game.doesntUntap("Hill Giant") shouldBe true
            // +0/+2: the 2/4 Bears survive the Giant's 3 damage.
            game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
            (game.findPermanent("Grizzly Bears") != null) shouldBe true

            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN) // opponent's turn
            game.state.activePlayerId shouldBe game.player2Id
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP) // our next turn, after untap
            game.state.activePlayerId shouldBe game.player1Id
            game.tapped("Hill Giant") shouldBe true
        }

        test("blocking two attackers fires once per attacker") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Two-Headed Giant of Foriys")
                .withCardAttachedTo(2, "Shield of the Righteous", "Two-Headed Giant of Foriys")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Hill Giant" to 2, "Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(
                mapOf("Two-Headed Giant of Foriys" to listOf("Hill Giant", "Grizzly Bears"))
            ).error shouldBe null
            game.state.stack.size shouldBe 2
            game.resolveStack()
            game.doesntUntap("Hill Giant") shouldBe true
            game.doesntUntap("Grizzly Bears") shouldBe true
        }

        test("another creature blocking doesn't trigger, and the equipped creature has vigilance") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Shield of the Righteous", "Grizzly Bears")
                .withCardOnBattlefield(2, "Wind Drake")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.tapped("Grizzly Bears") shouldBe false
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            // The equipped creature is the one blocked, not a blocker: no trigger.
            game.declareBlockers(mapOf("Wind Drake" to listOf("Grizzly Bears"))).error shouldBe null
            game.state.stack.size shouldBe 0
            game.doesntUntap("Grizzly Bears") shouldBe false
        }
    }
}

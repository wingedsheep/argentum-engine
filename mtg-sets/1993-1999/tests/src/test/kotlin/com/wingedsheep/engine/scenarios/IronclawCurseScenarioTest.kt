package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.DeclareBlockers
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class IronclawCurseScenarioTest : ScenarioTestBase() {
    init {
        test("compare attacker power with the blocker's toughness after all modifiers") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Dwarven Trader")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardAttachedTo(1, "Ironclaw Curse", "Hill Giant")
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2, "Dwarven Trader" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.state.projectedState.getToughness(game.findPermanent("Hill Giant")!!) shouldBe 2
            game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldNotBe null
            game.declareBlockers(mapOf("Hill Giant" to listOf("Dwarven Trader"))).error shouldBe null
        }

        test("the restriction still applies to an enchanted face-down creature") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardAttachedTo(1, "Ironclaw Curse", "Hill Giant")
                .build()
            val blocker = game.findPermanent("Hill Giant")!!
            game.state = game.state.updateEntity(blocker) { it.with(FaceDownComponent) }

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.state.projectedState.getToughness(blocker) shouldBe 1
            game.execute(
                DeclareBlockers(game.player2Id, mapOf(blocker to listOf(game.findPermanent("Grizzly Bears")!!)))
            ).error shouldNotBe null
        }
    }
}

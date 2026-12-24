package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class JabarisBannerScenarioTest : ScenarioTestBase() {
    init {
        test("printed and granted flanking trigger separately") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Jabari's Banner")
                .withCardOnBattlefield(1, "Zhalfirin Knight")
                .withCardOnBattlefield(2, "Hill Giant")
                .withLandsOnBattlefield(1, "Forest", 1)
                .build()
            game.execute(ActivateAbility(
                game.player1Id, game.findPermanent("Jabari's Banner")!!,
                cardRegistry.getCard("Jabari's Banner")!!.activatedAbilities[0].id,
                listOf(ChosenTarget.Permanent(game.findPermanent("Zhalfirin Knight")!!))
            )).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Zhalfirin Knight" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hill Giant" to listOf("Zhalfirin Knight"))).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Hill Giant")!!) shouldBe 1
        }
    }
}

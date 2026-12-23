package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class BattleCryScenarioTest : ScenarioTestBase() {
    init {
        test("untaps white creatures and boosts each creature declared blocking") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Glory Seeker", tapped = true)
                .withCardOnBattlefield(1, "Grizzly Bears", tapped = true)
                .withCardOnBattlefield(2, "Wall of Wood")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Battle Cry")
                .withLandsOnBattlefield(1, "Plains", 3)
                .build()

            game.castSpell(1, "Battle Cry").error shouldBe null
            game.resolveStack()
            game.state.getEntity(game.findPermanent("Glory Seeker")!!)!!.has<TappedComponent>() shouldBe false
            game.state.getEntity(game.findPermanent("Grizzly Bears")!!)!!.has<TappedComponent>() shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Glory Seeker" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf(
                "Wall of Wood" to listOf("Glory Seeker"),
                "Hill Giant" to listOf("Glory Seeker")
            )).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.state.projectedState.getToughness(game.findPermanent("Hill Giant")!!) shouldBe 4
            game.state.projectedState.getToughness(game.findPermanent("Wall of Wood")!!) shouldBe 4
        }
    }
}

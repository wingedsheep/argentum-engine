package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class IronFistHeroForHireScenarioTest : ScenarioTestBase() {

    init {
        test("choosing no targets still puts five counters on Iron Fist") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Iron Fist, Hero for Hire")
                .withLandsOnBattlefield(1, "Mountain", 8)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Iron Fist, Hero for Hire")!!
            val ability = cardRegistry.getCard("Iron Fist, Hero for Hire")!!.script.activatedAbilities.single()
            val activate = ActivateAbility(game.player1Id, source, ability.id)
            game.execute(activate).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()
            game.state.projectedState.getPower(source) shouldBe 7
            game.getLifeTotal(2) shouldBe 20
        }

        test("the announced damage split hits a player and a creature before the counters") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Iron Fist, Hero for Hire")
                .withLandsOnBattlefield(1, "Mountain", 8)
                .withCardOnBattlefield(2, "Hill Giant")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Iron Fist, Hero for Hire")!!
            val giant = game.findPermanent("Hill Giant")!!
            val ability = cardRegistry.getCard("Iron Fist, Hero for Hire")!!.script.activatedAbilities.single()
            game.execute(ActivateAbility(
                game.player1Id, source, ability.id,
                targets = listOf(ChosenTarget.Permanent(giant), ChosenTarget.Player(game.player2Id)),
                damageDistribution = mapOf(giant to 3, game.player2Id to 2)
            )).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(source) shouldBe 7
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.getLifeTotal(2) shouldBe 18
        }
    }
}

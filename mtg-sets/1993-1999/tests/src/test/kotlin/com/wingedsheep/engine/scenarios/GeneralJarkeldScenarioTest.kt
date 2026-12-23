package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.engine.state.components.combat.BlockingComponent
import io.kotest.matchers.shouldBe

class GeneralJarkeldScenarioTest : ScenarioTestBase() {
    init {
        test("exchanges every exclusive blocker between two legal attackers") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "General Jarkeld")
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Wall of Wood")
                .withCardOnBattlefield(2, "Glory Seeker")
                .inPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                .build()

            game.declareAttackers(mapOf("Craw Wurm" to 2, "Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf(
                "Wall of Wood" to listOf("Craw Wurm"),
                "Glory Seeker" to listOf("Grizzly Bears")
            )).error shouldBe null
            game.passPriority()
            val wurm = game.findPermanent("Craw Wurm")!!
            val bear = game.findPermanent("Grizzly Bears")!!
            game.execute(ActivateAbility(
                game.player1Id,
                game.findPermanent("General Jarkeld")!!,
                cardRegistry.getCard("General Jarkeld")!!.script.activatedAbilities.single().id,
                listOf(ChosenTarget.Permanent(wurm), ChosenTarget.Permanent(bear))
            )).error shouldBe null
            game.resolveStack()
            val wall = game.state.getEntity(game.findPermanent("Wall of Wood")!!)!!
            val seeker = game.state.getEntity(game.findPermanent("Glory Seeker")!!)!!
            wall.get<BlockingComponent>()!!.blockedAttackerIds.toList() shouldBe listOf(bear)
            seeker.get<BlockingComponent>()!!.blockedAttackerIds.toList() shouldBe listOf(wurm)
        }
    }
}

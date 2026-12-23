package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class DwarvenSeaClanScenarioTest : ScenarioTestBase() {
    init {
        test("a combatant must have a controller with an Island, and the damage waits for end of combat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Dwarven Sea Clan")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Island")
                .withCardOnBattlefield(2, "Wall of Stone")
                .build()
            val clan = game.findPermanent("Dwarven Sea Clan")!!
            val ability = cardRegistry.getCard("Dwarven Sea Clan")!!.activatedAbilities.single().id
            fun shoot(name: String) = game.execute(ActivateAbility(
                game.player1Id, clan, ability, listOf(ChosenTarget.Permanent(game.findPermanent(name)!!))
            ))

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Wall of Stone" to listOf("Grizzly Bears"))).error shouldBe null
            if (game.state.priorityPlayerId != game.player1Id) game.passPriority()
            shoot("Wall of Stone").error shouldNotBe null
            shoot("Grizzly Bears").error shouldBe null
            game.resolveStack()

            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
        }
    }
}

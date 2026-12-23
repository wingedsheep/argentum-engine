package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class AcidicDaggerScenarioTest : ScenarioTestBase() {
    init {
        test("combat damage destroys a larger non-Wall blocker and the targeted creature's departure costs the Dagger") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Acidic Dagger")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
            game.execute(ActivateAbility(
                game.player1Id,
                game.findPermanent("Acidic Dagger")!!,
                cardRegistry.getCard("Acidic Dagger")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!))
            )).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hill Giant" to listOf("Grizzly Bears"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)
            game.resolveStack()
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(1, "Acidic Dagger") shouldBe true
        }
    }
}

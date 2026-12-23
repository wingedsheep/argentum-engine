package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class ArcumsSleighScenarioTest : ScenarioTestBase() {
    init {
        test("the defending player's snow land permits vigilance only during combat") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Arcum's Sleigh")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardOnBattlefield(2, "Snow-Covered Island")
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val activate = ActivateAbility(
                game.player1Id, game.findPermanent("Arcum's Sleigh")!!,
                cardRegistry.getCard("Arcum's Sleigh")!!.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(bears))
            )
            (game.execute(activate).error != null) shouldBe true
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.execute(activate).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(bears, Keyword.VIGILANCE) shouldBe true
        }
    }
}

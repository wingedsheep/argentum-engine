package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.IgnoreStaticEffect
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class VolrathsCurseScenarioTest : ScenarioTestBase() {
    init {
        test("only the enchanted creature controller may sacrifice to lift the restrictions") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Forest")
                .withCardOnBattlefield(2, "Island")
                .withCardAttachedTo(2, "Volrath's Curse", "Grizzly Bears")
                .build()
            val aura = game.findPermanent("Volrath's Curse")!!
            val mine = game.findPermanent("Forest")!!
            val theirs = game.findPermanent("Island")!!
            val creature = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.cantAttack(creature) shouldBe true
            game.execute(IgnoreStaticEffect(game.player1Id, aura, sacrificeId = theirs)).error shouldNotBe null
            game.execute(IgnoreStaticEffect(game.player1Id, aura, sacrificeId = mine)).error shouldBe null
            game.isInGraveyard(1, "Forest") shouldBe true
            game.state.projectedState.cantAttack(creature) shouldBe false
            game.state.projectedState.cantBlock(creature) shouldBe false
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.projectedState.cantAttack(creature) shouldBe true
        }
    }
}

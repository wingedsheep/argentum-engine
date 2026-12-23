package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class HeartWolfScenarioTest : ScenarioTestBase() {
    init {
        test("a Dwarf returning to hand during combat triggers the Wolf's sacrifice") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Heart Wolf")
                .withCardOnBattlefield(1, "Dwarven Trader")
                .withCardInHand(1, "Unsummon")
                .withCardOnBattlefield(1, "Island")
                .build()
            val wolf = game.findPermanent("Heart Wolf")!!
            val dwarf = game.findPermanent("Dwarven Trader")!!
            val ability = ActivateAbility(
                game.player1Id, wolf, cardRegistry.getCard("Heart Wolf")!!.activatedAbilities.single().id,
                listOf(ChosenTarget.Permanent(dwarf))
            )
            game.execute(ability).error shouldNotBe null
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.execute(ability).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(dwarf) shouldBe 3

            game.castSpell(1, "Unsummon", dwarf).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Dwarven Trader") shouldBe true
            game.isInGraveyard(1, "Heart Wolf") shouldBe true
        }
    }
}

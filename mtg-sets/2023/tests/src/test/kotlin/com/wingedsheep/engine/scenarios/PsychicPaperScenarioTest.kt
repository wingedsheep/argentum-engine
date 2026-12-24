package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class PsychicPaperScenarioTest : ScenarioTestBase() {
    init {
        test("equipping replaces the name and creature type and re-equipping the same host makes no new choice") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Psychic Paper")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Island", 4)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bear = game.findPermanent("Grizzly Bears")!!
            val paper = game.findPermanent("Psychic Paper")!!
            fun equip() {
                game.execute(ActivateAbility(
                    game.player1Id, paper, cardRegistry.getCard("Psychic Paper")!!.activatedAbilities.first().id,
                    listOf(ChosenTarget.Permanent(bear))
                )).error shouldBe null
                game.resolveStack()
            }
            equip()
            for (value in listOf("Hill Giant", "Zombie")) {
                val decision = game.getPendingDecision() as ChooseOptionDecision
                game.submitDecision(OptionChosenResponse(decision.id, decision.options.indexOf(value))).error shouldBe null
                game.resolveStack()
            }
            game.state.projectedState.getName(bear) shouldBe "Hill Giant"
            game.state.projectedState.hasSubtype(bear, "Bear") shouldBe false
            game.state.projectedState.hasSubtype(bear, "Zombie") shouldBe true
            equip()
            game.hasPendingDecision() shouldBe false
        }
    }
}

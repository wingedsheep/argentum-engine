package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.matchers.shouldBe

class MirageMockeryScenarioTest : ScenarioTestBase() {

    init {
        test("entwine copies an artifact creature and a nonartifact creature") {
            val game = scenario().withPlayers()
                .withCardInHand(1, "Mirage Mockery")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(1, "Ornithopter")
                .withLandsOnBattlefield(1, "Island", 6)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val artifact = ChosenTarget.Permanent(game.findPermanent("Ornithopter")!!)
            val creature = ChosenTarget.Permanent(game.findPermanent("Grizzly Bears")!!)
            game.execute(CastSpell(
                game.player1Id, game.findCardsInHand(1, "Mirage Mockery").single(),
                targets = listOf(artifact, creature), chosenModes = listOf(0, 1),
                modeTargetsOrdered = listOf(listOf(artifact), listOf(creature)),
                declaredCostSlot = ChoiceSlot.ENTWINED
            )).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay().error shouldBe null
            game.resolveStack()
            val copies = game.state.getBattlefield().filter { game.state.getEntity(it)!!.has<TokenComponent>() }
            copies.size shouldBe 2
            copies.map { game.state.projectedState.getPower(it) }.filterNotNull().sorted() shouldBe listOf(0, 2)
        }
    }
}

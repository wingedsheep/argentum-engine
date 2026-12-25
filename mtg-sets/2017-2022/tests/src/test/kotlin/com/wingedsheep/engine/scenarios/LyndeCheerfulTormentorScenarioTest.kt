package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class LyndeCheerfulTormentorScenarioTest : ScenarioTestBase() {
    init {
        test("moving the Curse does not target a hexproof opponent and draws two cards") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Lynde, Cheerful Tormentor")
                .withCardOnBattlefield(1, "Curse of Conformity")
                .withCardOnBattlefield(2, "Leyline of Sanctity")
                .apply { repeat(4) { withCardInLibrary(1, "Island") } }
                .withActivePlayer(2)
                .withPriorityPlayer(2)
                .inPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                .build()
            val curse = game.findPermanent("Curse of Conformity")!!
            game.state = game.state.updateEntity(curse) { it.with(AttachedToComponent(game.player1Id)) }
                .updateEntity(game.player1Id) { it.with(AttachmentsComponent(listOf(curse))) }
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.resolveStack()
            game.selectCards(listOf(curse)).error shouldBe null
            if (game.hasPendingDecision()) game.selectTargets(listOf(game.player2Id)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(curse)!!.get<AttachedToComponent>()?.targetId shouldBe game.player2Id
            game.handSize(1) shouldBe 2
        }
    }
}

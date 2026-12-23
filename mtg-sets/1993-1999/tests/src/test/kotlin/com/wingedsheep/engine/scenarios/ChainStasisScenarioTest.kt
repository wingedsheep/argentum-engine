package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class ChainStasisScenarioTest : ScenarioTestBase() {
    init {
        test("declining to tap still lets the target's controller pay and retarget a copy") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Chain Stasis")
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(2, "Island", 3)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Chain Stasis", bears).error shouldBe null
            game.resolveStack()
            game.answerYesNo(false).error shouldBe null
            (game.getPendingDecision() as YesNoDecision).playerId shouldBe game.player2Id
            game.answerYesNo(true).error shouldBe null
            game.submitManaSourcesAutoPay().error shouldBe null
            game.selectCards(listOf(giant)).error shouldBe null
            game.state.getEntity(game.state.stack.single())!!.get<SpellOnStackComponent>()!!.casterId shouldBe game.player2Id
            game.resolveStack()
            (game.getPendingDecision() as YesNoDecision).playerId shouldBe game.player2Id
            game.answerYesNo(true).error shouldBe null
            val mode = game.getPendingDecision() as ChooseOptionDecision
            game.submitDecision(OptionChosenResponse(mode.id, 0)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe false
            game.state.getEntity(giant)!!.has<TappedComponent>() shouldBe true
        }

        for (keepTarget in listOf(true, false)) {
            val choice = if (keepTarget) "keep the original target" else "decline the copy"
            test("with no other creature, the payer can $choice after paying") {
                val game = scenario().withPlayers()
                    .withCardOnBattlefield(2, "Grizzly Bears")
                    .withCardInHand(1, "Chain Stasis")
                    .withLandsOnBattlefield(1, "Island", 1)
                    .withLandsOnBattlefield(2, "Island", 3)
                    .build()
                val bears = game.findPermanent("Grizzly Bears")!!
                game.castSpell(1, "Chain Stasis", bears).error shouldBe null
                game.resolveStack()
                game.answerYesNo(false).error shouldBe null
                game.answerYesNo(true).error shouldBe null
                game.submitManaSourcesAutoPay().error shouldBe null
                val target = game.getPendingDecision() as SelectCardsDecision
                target.options shouldBe listOf(bears)
                target.minSelections shouldBe 0
                game.selectCards(if (keepTarget) listOf(bears) else emptyList()).error shouldBe null
                if (keepTarget) {
                    game.resolveStack()
                    game.answerYesNo(true).error shouldBe null
                    val mode = game.getPendingDecision() as ChooseOptionDecision
                    game.submitDecision(OptionChosenResponse(mode.id, 0)).error shouldBe null
                }
                game.resolveStack()
                game.state.stack.size shouldBe 0
                game.getPendingDecision() shouldBe null
                game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe keepTarget
            }
        }
    }
}

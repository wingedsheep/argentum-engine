package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

class DeepGnomeTerramancerScenarioTest : ScenarioTestBase() {
    init {
        test("playing a land does not trigger Mold Earth but fetching a land does") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Deep Gnome Terramancer")
                .withCardInLibrary(2, "Plains")
                .withCardInLibrary(1, "Island")
                .withLandsOnBattlefield(1, "Forest", 1)
                .withCardInHand(1, "Swamp")
                .withCardInHand(1, "Rampant Growth")
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val land = game.findCardsInHand(1, "Swamp").single()
            game.execute(PlayLand(game.player1Id, land)).error shouldBe null
            game.state.stack.size shouldBe 0
            game.castSpell(1, "Rampant Growth").error shouldBe null
            game.resolveStack()
            val search = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            game.selectCards(listOf(search.options.single())).error shouldBe null
            game.resolveStack()
            game.hasPendingDecision() shouldBe true
            game.answerYesNo(true).error shouldBe null
            val plains = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>().options.single()
            game.selectCards(listOf(plains)).error shouldBe null
            game.resolveStack()
            game.findPermanent("Plains") shouldBe plains
        }
    }
}

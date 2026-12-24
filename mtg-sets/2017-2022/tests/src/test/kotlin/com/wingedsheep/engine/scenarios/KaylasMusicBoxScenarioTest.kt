package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.brc.cards.KaylasMusicBox
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class KaylasMusicBoxScenarioTest : ScenarioTestBase() {
    init {
        test("a face-down exiled land needs the second ability before it is playable") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Kayla's Music Box")
                .withCardOnBattlefield(1, "Plains")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val source = game.findPermanent("Kayla's Music Box")!!
            val forest = game.findCardsInLibrary(1, "Forest").single()
            fun canPlay() = game.getLegalActions(1).any { (it.action as? PlayLand)?.cardId == forest }
            game.execute(ActivateAbility(game.player1Id, source, KaylasMusicBox.activatedAbilities.first().id)).error shouldBe null
            game.resolveStack()
            game.isInExile(1, "Forest") shouldBe true
            canPlay() shouldBe false
            repeat(2) {
                game.passUntilPhase(Phase.ENDING, Step.END)
                game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            }
            game.execute(ActivateAbility(game.player1Id, source, KaylasMusicBox.activatedAbilities.last().id)).error shouldBe null
            game.resolveStack()
            canPlay() shouldBe true
        }
    }
}

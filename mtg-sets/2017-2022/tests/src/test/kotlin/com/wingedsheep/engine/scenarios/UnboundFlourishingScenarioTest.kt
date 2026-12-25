package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class UnboundFlourishingScenarioTest : ScenarioTestBase() {
    init {
        test("Only permanent spells get their X doubled, while a sorcery is copied with the original X") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Unbound Flourishing")
                .withCardInHand(1, "Ivy Elemental")
                .withCardInHand(1, "Exsanguinate")
                .withLandsOnBattlefield(1, "Forest", 3)
                .withLandsOnBattlefield(1, "Swamp", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castXSpell(1, "Ivy Elemental", 2).error shouldBe null
            game.resolveStack()
            val ivy = game.findPermanent("Ivy Elemental")!!
            game.state.projectedState.getPower(ivy) shouldBe 4
            game.state.spellsCastThisTurnByPlayer[game.player1Id]!!.single().manaValue shouldBe 3

            game.castXSpell(1, "Exsanguinate", 3).error shouldBe null
            game.passPriority()
            game.passPriority()
            game.state.stack.size shouldBe 2
            game.resolveStack()
            game.getLifeTotal(2) shouldBe 14
            game.getLifeTotal(1) shouldBe 26
        }
    }
}

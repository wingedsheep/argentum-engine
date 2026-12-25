package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class RoothaMasteringTheMomentScenarioTest : ScenarioTestBase() {
    init {
        test("Rootha uses the greatest instant or sorcery mana value including X") {
            val game = scenario()
                .withPlayers()
                .withCardOnBattlefield(1, "Rootha, Mastering the Moment")
                .withCardInHand(1, "Exsanguinate")
                .withCardInHand(1, "Exsanguinate")
                .withCardInHand(1, "Ivy Elemental")
                .withLandsOnBattlefield(1, "Swamp", 12)
                .withLandsOnBattlefield(1, "Forest", 8)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castXSpell(1, "Exsanguinate", 2).error shouldBe null
            game.resolveStack()
            game.castXSpell(1, "Exsanguinate", 1).error shouldBe null
            game.resolveStack()
            game.castXSpell(1, "Ivy Elemental", 6).error shouldBe null
            game.resolveStack()
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.resolveStack()
            val elemental = game.findPermanents("Elemental Token").single()
            game.state.projectedState.getPower(elemental) shouldBe 4
            game.state.projectedState.hasKeyword(elemental, Keyword.FLYING) shouldBe true
            game.state.projectedState.hasKeyword(elemental, Keyword.HASTE) shouldBe true
        }
    }
}

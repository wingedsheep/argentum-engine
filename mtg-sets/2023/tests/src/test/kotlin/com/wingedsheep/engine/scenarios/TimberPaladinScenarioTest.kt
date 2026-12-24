package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

class TimberPaladinScenarioTest : ScenarioTestBase() {

    init {
        test("an opponent’s Aura also counts and removing it recalculates the base and keywords") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Timber Paladin")
                .withCardAttachedTo(1, "Flight", "Timber Paladin")
                .withCardAttachedTo(1, "Holy Strength", "Timber Paladin")
                .withCardAttachedTo(2, "Pacifism", "Timber Paladin")
                .withCardInHand(1, "Disenchant")
                .withLandsOnBattlefield(1, "Plains", 2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val paladin = game.findPermanent("Timber Paladin")!!
            game.state.projectedState.getPower(paladin) shouldBe 11
            game.state.projectedState.hasKeyword(paladin, Keyword.TRAMPLE) shouldBe true
            game.castSpell(1, "Disenchant", game.findPermanent("Pacifism")!!).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(paladin) shouldBe 6
            game.state.projectedState.hasKeyword(paladin, Keyword.VIGILANCE) shouldBe true
            game.state.projectedState.hasKeyword(paladin, Keyword.TRAMPLE) shouldBe false
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Lucent Liminid — An enchantment as well as a creature, from before that was usual. */
class LucentLiminidScenarioTest : ScenarioTestBase() {

    init {
        test("it is a 3/3 flyer that enchantment removal can destroy") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Lucent Liminid")
                .withCardInHand(1, "Disenchant")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val liminid = game.findPermanent("Lucent Liminid")!!
            game.state.projectedState.isCreature(liminid) shouldBe true
            game.state.projectedState.hasKeyword(liminid, Keyword.FLYING) shouldBe true
            game.castSpell(1, "Disenchant", liminid).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(2, "Lucent Liminid") shouldBe true
        }
    }
}

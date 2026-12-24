package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.shouldBe

class RootwaterShamanScenarioTest : ScenarioTestBase() {
    init {
        test("grants flash for enchant creature but not enchant land") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Rootwater Shaman")
                .withCardInHand(1, "Wild Growth")
                .withCardInHand(1, "Rancor")
                .withLandsOnBattlefield(1, "Forest", 2)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
            game.castSpell(1, "Wild Growth", game.findPermanent("Forest")!!).error shouldNotBe null
            game.castSpell(1, "Rancor", game.findPermanent("Rootwater Shaman")!!).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(game.findPermanent("Rootwater Shaman")!!) shouldBe 4
        }
    }
}

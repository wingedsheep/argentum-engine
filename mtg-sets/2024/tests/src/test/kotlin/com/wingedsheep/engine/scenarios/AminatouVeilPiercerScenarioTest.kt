package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.mechanics.MiracleGrants
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.ManaCost
import io.kotest.matchers.shouldBe

class AminatouVeilPiercerScenarioTest : ScenarioTestBase() {
    init {
        test("miracle removes up to four generic mana and preserves colored symbols") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, "Aminatou, Veil Piercer")
                .withCardInHand(1, "They Came from the Pipes")
                .withCardInHand(1, "Demonic Covenant")
                .withCardInHand(1, "Grizzly Bears")
                .build()
            fun miracle(name: String) = MiracleGrants.effectiveMiracle(
                game.state, game.findCardsInHand(1, name).single(), cardRegistry.getCard(name),
                game.player1Id, cardRegistry, services.predicateEvaluator
            )?.cost
            miracle("They Came from the Pipes") shouldBe ManaCost.parse("{U}")
            miracle("Demonic Covenant") shouldBe ManaCost.parse("{B}{B}")
            miracle("Grizzly Bears") shouldBe null
        }
    }
}

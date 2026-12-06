package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Call to Mind (M11) — return target instant or sorcery card from your graveyard to your hand. */
class CallToMindScenarioTest : ScenarioTestBase() {
    init {
        test("returns an instant from your graveyard to your hand") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Call to Mind")
                .withCardInGraveyard(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Island", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bolt = game.findCardsInGraveyard(1, "Lightning Bolt").single()

            game.castSpellTargetingGraveyardCard(1, "Call to Mind", listOf(bolt)).error shouldBe null
            game.resolveStack()

            game.isInHand(1, "Lightning Bolt") shouldBe true
        }

        test("can't target a creature card or an opponent's instant") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Call to Mind")
                .withCardInGraveyard(1, "Grizzly Bears")
                .withCardInGraveyard(2, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Island", 3)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findCardsInGraveyard(1, "Grizzly Bears").single()
            val theirBolt = game.findCardsInGraveyard(2, "Lightning Bolt").single()

            game.castSpellTargetingGraveyardCard(1, "Call to Mind", listOf(bears)).error shouldNotBe null
            game.castSpellTargetingGraveyardCard(1, "Call to Mind", listOf(theirBolt)).error shouldNotBe null
        }
    }
}

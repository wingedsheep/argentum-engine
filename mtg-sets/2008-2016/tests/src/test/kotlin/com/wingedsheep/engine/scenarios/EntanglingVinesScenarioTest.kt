package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Entangling Vines (M10) — enchant tapped creature; it doesn't untap during its controller's untap step. */
class EntanglingVinesScenarioTest : ScenarioTestBase() {
    init {
        test("can't enchant an untapped creature") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInHand(1, "Entangling Vines")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castSpell(1, "Entangling Vines", bears).error shouldNotBe null
        }

        test("the enchanted tapped creature stays tapped through its controller's untap step") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(2, "Grizzly Bears", tapped = true)
                .withCardInHand(1, "Entangling Vines")
                .withLandsOnBattlefield(1, "Forest", 4)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castSpell(1, "Entangling Vines", bears).error shouldBe null
            game.resolveStack()
            game.findPermanent("Entangling Vines") shouldNotBe null

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player2Id
            withClue("Grizzly Bears skipped its untap") {
                game.state.getEntity(bears)?.has<TappedComponent>() shouldBe true
            }
        }
    }
}

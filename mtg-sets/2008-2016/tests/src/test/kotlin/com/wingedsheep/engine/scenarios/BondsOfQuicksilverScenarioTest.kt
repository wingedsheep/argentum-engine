package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Bonds of Quicksilver (SOM #29, {3}{U}, Enchantment — Aura).
 *
 *   Flash
 *   Enchant creature
 *   Enchanted creature doesn't untap during its controller's untap step.
 */
class BondsOfQuicksilverScenarioTest : ScenarioTestBase() {

    private fun TestGame.isTapped(id: EntityId) = state.getEntity(id)?.get<TappedComponent>() != null

    init {
        test("flashed in on the opponent's turn, it keeps the enchanted creature tapped through its untap step") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Bonds of Quicksilver")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardOnBattlefield(2, "Grizzly Bears", tapped = true)
                .withCardOnBattlefield(2, "Hill Giant", tapped = true)
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .withActivePlayer(2)
                .withPriorityPlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            withClue("Flash lets it be cast on the opponent's turn") {
                game.castSpell(1, "Bonds of Quicksilver", bears).error shouldBe null
            }
            game.resolveStack()

            val bonds = game.findPermanent("Bonds of Quicksilver")!!
            game.state.getEntity(bonds)?.get<AttachedToComponent>()?.targetId shouldBe bears

            // Through player 1's turn to the opponent's next upkeep.
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player2Id
            withClue("the enchanted creature skips its controller's untap step") {
                game.isTapped(bears) shouldBe true
            }
            withClue("the opponent's other creature untaps normally") {
                game.isTapped(giant) shouldBe false
            }
        }
    }
}

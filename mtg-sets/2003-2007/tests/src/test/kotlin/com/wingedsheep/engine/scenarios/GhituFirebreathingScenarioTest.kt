package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Ghitu Firebreathing — {R}: enchanted creature gets +1/+0 until end of turn; {R}: return this Aura to
 * its owner's hand.
 */
class GhituFirebreathingScenarioTest : ScenarioTestBase() {
    init {
        test("pumps the enchanted creature, then bounces itself") {
            val game = scenario()
                .withPlayers("First", "Second")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Ghitu Firebreathing", "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .build()

            val (pump, bounce) = cardRegistry.getCard("Ghitu Firebreathing")!!.activatedAbilities.map { it.id }
            val aura = game.findPermanent("Ghitu Firebreathing")!!
            val bears = game.findPermanent("Grizzly Bears")!!

            game.execute(ActivateAbility(game.player1Id, aura, pump)).error shouldBe null
            game.resolveStack()
            game.state.projectedState.getPower(bears) shouldBe 3
            game.state.projectedState.getToughness(bears) shouldBe 2

            game.execute(ActivateAbility(game.player1Id, aura, bounce)).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Ghitu Firebreathing") shouldBe true
        }
    }
}

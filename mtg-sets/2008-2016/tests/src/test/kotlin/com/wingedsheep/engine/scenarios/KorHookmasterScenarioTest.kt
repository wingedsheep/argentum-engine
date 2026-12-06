package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Kor Hookmaster (ZEN #20) — {2}{W} 2/2. "When this creature enters, tap target creature an opponent controls. That creature doesn't untap during its controller's next untap step."
 */
class KorHookmasterScenarioTest : ScenarioTestBase() {
    init {
        test("taps an opponent's creature, which stays tapped through its controller's next untap step") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Kor Hookmaster")
                .withLandsOnBattlefield(1, "Plains", 3)
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Kor Hookmaster").error shouldBe null
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
            game.selectTargets(listOf(bears)).error shouldBe null
            game.resolveStack()
            game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe true

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player2Id
            game.state.getEntity(bears)!!.has<TappedComponent>() shouldBe true
        }
    }
}

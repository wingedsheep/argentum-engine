package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/** Blazing Blade Askari — Flanking; {2}: it becomes colorless until end of turn. */
class BlazingBladeAskariScenarioTest : ScenarioTestBase() {
    init {
        fun board() = scenario()
            .withPlayers("First", "Second")
            .withCardOnBattlefield(1, "Blazing Blade Askari")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        test("{2} makes it colorless, and it is red again once the turn ends") {
            val game = board()
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .build()
            val askari = game.findPermanent("Blazing Blade Askari")!!
            game.state.projectedState.colorSetOf(askari) shouldBe setOf(Color.RED)

            val becomeColorless = cardRegistry.getCard("Blazing Blade Askari")!!.activatedAbilities[0].id
            game.execute(
                ActivateAbility(playerId = game.player1Id, sourceId = askari, abilityId = becomeColorless)
            ).error shouldBe null
            game.resolveStack()
            game.state.projectedState.colorSetOf(askari) shouldBe emptySet()

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.state.activePlayerId shouldBe game.player2Id
            game.state.projectedState.colorSetOf(askari) shouldBe setOf(Color.RED)
        }

        test("a creature without flanking that blocks it gets -1/-1") {
            val game = board()
                .withCardOnBattlefield(2, "Grizzly Bears")
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Blazing Blade Askari" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Grizzly Bears" to listOf("Blazing Blade Askari"))).error shouldBe null
            game.resolveStack()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.state.projectedState.getPower(bears) shouldBe 1
            game.state.projectedState.getToughness(bears) shouldBe 1
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.player.ExtraTurnsComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe

/**
 * Notorious Throng (MOR #45, {3}{U} Kindred Sorcery — Rogue).
 *
 *   Prowl {5}{U}
 *   Create X 1/1 black Faerie Rogue creature tokens with flying, where X is the damage dealt to your
 *   opponents this turn. If this spell's prowl cost was paid, take an extra turn after this one.
 */
class NotoriousThrongScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInHand(1, "Notorious Throng")
        .withCardOnBattlefield(1, "Prickly Boggart")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withLandsOnBattlefield(1, "Island", 6)
        .withCardInLibrary(1, "Island")
        .withCardInLibrary(2, "Island")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    /** Prickly Boggart (a Goblin Rogue, 1 power) and Grizzly Bears connect: 3 damage to the opponent. */
    private fun ScenarioTestBase.TestGame.attackForThree() {
        passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
        declareAttackers(mapOf("Prickly Boggart" to 2, "Grizzly Bears" to 2)).error shouldBe null
        passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
        declareNoBlockers().error shouldBe null
        passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
        getLifeTotal(2) shouldBe 17
    }

    private fun ScenarioTestBase.TestGame.tokens() =
        state.getBattlefield().count { state.getEntity(it)?.has<TokenComponent>() == true }

    private fun ScenarioTestBase.TestGame.pendingExtraTurns() =
        state.getEntity(player1Id)?.get<ExtraTurnsComponent>()?.pending?.size ?: 0

    init {
        test("before any damage, it creates no tokens") {
            val game = board()
            game.castSpell(1, "Notorious Throng").error shouldBe null
            game.resolveStack()
            game.tokens() shouldBe 0
            game.pendingExtraTurns() shouldBe 0
        }

        test("cast for its mana cost after 3 damage: three flying Faerie Rogues, no extra turn") {
            val game = board()
            game.attackForThree()
            game.castSpell(1, "Notorious Throng").error shouldBe null
            game.resolveStack()
            game.tokens() shouldBe 3
            game.pendingExtraTurns() shouldBe 0
        }

        test("prowled for {5}{U} after the Rogue connects: three tokens and an extra turn") {
            val game = board()
            game.attackForThree()
            game.execute(
                CastSpell(
                    game.player1Id, game.findCardsInHand(1, "Notorious Throng").first(),
                    useAlternativeCost = true, alternativeCostType = AlternativeCostType.PROWL,
                )
            ).error shouldBe null
            game.resolveStack()
            game.tokens() shouldBe 3
            game.pendingExtraTurns() shouldBe 1
        }
    }
}

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Needlebite Trap (ZEN #105) — "If an opponent gained life this turn, you may pay {B} rather than pay
 * this spell's mana cost. Target player loses 5 life and you gain 5 life."
 *
 * An opponent's life gain springs the {B} cost; the caster's own life gain doesn't.
 */
class NeedlebiteTrapScenarioTest : ScenarioTestBase() {

    private fun TestGame.castTrap(alternative: Boolean): ExecutionResult {
        val trap = state.getHand(player1Id).first { state.getEntity(it)?.get<CardComponent>()?.name == "Needlebite Trap" }
        return execute(
            CastSpell(
                playerId = player1Id,
                cardId = trap,
                targets = listOf(ChosenTarget.Player(player2Id)),
                useAlternativeCost = alternative,
                alternativeCostType = if (alternative) AlternativeCostType.SELF_ALTERNATIVE else null,
            )
        )
    }

    private fun board(nourishPlayer: Int) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInHand(1, "Needlebite Trap")
        .withLandsOnBattlefield(1, "Swamp", 1)
        .withCardInHand(nourishPlayer, "Nourish")
        .withLandsOnBattlefield(nourishPlayer, "Forest", 2)
        .withActivePlayer(2)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    init {
        test("an opponent gaining life springs the {B} cost; the target loses 5 and the caster gains 5") {
            val game = board(nourishPlayer = 2).build()

            game.castSpell(2, "Nourish").error shouldBe null
            game.resolveStack()
            withClue("the opponent gained 6") { game.getLifeTotal(2) shouldBe 26 }
            game.passPriority()

            game.castTrap(alternative = true).error shouldBe null
            game.resolveStack()

            withClue("target player loses 5 life") { game.getLifeTotal(2) shouldBe 21 }
            withClue("the caster gains 5 life") { game.getLifeTotal(1) shouldBe 25 }
        }

        test("the caster's own life gain doesn't spring the trap") {
            val game = board(nourishPlayer = 1).build()

            game.passPriority()
            game.castSpell(1, "Nourish").error shouldBe null
            game.resolveStack()
            withClue("the caster gained 6") { game.getLifeTotal(1) shouldBe 26 }

            if (game.state.priorityPlayerId != game.player1Id) game.passPriority()
            withClue("no opponent gained life, so {B} isn't enough") {
                game.castTrap(alternative = true).error shouldNotBe null
            }
            game.getLifeTotal(2) shouldBe 20
        }
    }
}

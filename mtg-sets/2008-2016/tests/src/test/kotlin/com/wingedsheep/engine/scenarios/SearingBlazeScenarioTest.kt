package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Searing Blaze (WWK #90, {R}{R} Instant).
 *
 *   Searing Blaze deals 1 damage to target player or planeswalker and 1 damage to target creature
 *   that player or that planeswalker's controller controls.
 *   Landfall — If you had a land enter the battlefield under your control this turn, Searing Blaze
 *   deals 3 damage to that player or planeswalker and 3 damage to that creature instead.
 *
 * Pins the 1+1 vs 3+3 switch on the landfall tracker (checked on resolution) and the dependent
 * creature target, which must be controlled by the targeted player.
 */
class SearingBlazeScenarioTest : ScenarioTestBase() {

    private fun board() = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInHand(1, "Searing Blaze")
        .withCardInHand(1, "Mountain")
        .withLandsOnBattlefield(1, "Mountain", 2)
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardOnBattlefield(2, "Hill Giant")
        .withCardInLibrary(1, "Mountain")
        .withCardInLibrary(2, "Mountain")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.castBlaze(player: EntityId, creature: EntityId): ExecutionResult {
        val blaze = state.getHand(player1Id).first {
            state.getEntity(it)?.get<CardComponent>()?.name == "Searing Blaze"
        }
        return execute(
            CastSpell(
                player1Id, blaze,
                targets = listOf(ChosenTarget.Player(player), ChosenTarget.Permanent(creature)),
            )
        )
    }

    init {
        test("without landfall it deals 1 damage to the player and 1 to their creature") {
            val game = board()
            val giant = game.findPermanent("Hill Giant")!!

            game.castBlaze(game.player2Id, giant).error shouldBe null
            game.resolveStack()

            game.getLifeTotal(2) shouldBe 19
            game.state.getEntity(giant)?.get<DamageComponent>()?.amount shouldBe 1
            game.findPermanent("Hill Giant") shouldNotBe null
        }

        test("with landfall it deals 3 damage to each instead") {
            val game = board()
            val giant = game.findPermanent("Hill Giant")!!
            val mountain = game.findCardsInHand(1, "Mountain").first()
            game.execute(PlayLand(game.player1Id, mountain)).error shouldBe null
            game.resolveStack()

            game.castBlaze(game.player2Id, giant).error shouldBe null
            game.resolveStack()

            withClue("3 to the opponent, 3 kills the 3/3 Hill Giant") {
                game.getLifeTotal(2) shouldBe 17
                game.isInGraveyard(2, "Hill Giant") shouldBe true
            }
        }

        test("the creature must be controlled by the targeted player") {
            val game = board()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castBlaze(game.player2Id, bears).error shouldNotBe null
        }
    }
}

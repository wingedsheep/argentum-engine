package com.wingedsheep.ai.engine

import com.wingedsheep.ai.puzzles.advanceToDeclaration
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.DeclareBlockers
import com.wingedsheep.engine.core.IgnoreStaticEffect
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.core.SubmitDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * The Strategist's opt-out follow-ups (`optOutFollowUps`): under an opponent's Leonin Arbiter
 * ("Players can't search libraries. Any player may pay {2} for that player to ignore this effect
 * until end of turn"), the AI pays the {2} when the play after it searches — Wood Elves' Forest —
 * and never for a play that doesn't.
 */
class OptOutFollowUpTest : ScenarioTestBase() {

    private fun TestGame.choice() = AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE).chooseAction(state)

    private fun TestGame.letAiPlayOutMain(limit: Int = 20) {
        val ai = AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE)
        repeat(limit) {
            if (state.step != Step.PRECOMBAT_MAIN) return
            val decision = state.pendingDecision
            if (decision != null) {
                execute(SubmitDecision(decision.playerId, ai.respondToDecision(state, decision))).error shouldBe null
                return@repeat
            }
            val priority = state.priorityPlayerId ?: return
            execute(if (priority == player1Id) ai.chooseAction(state) else PassPriority(priority)).error shouldBe null
        }
    }

    // A full library: a search that thins a two-card library reads as a step toward decking.
    private fun position(spell: String) = scenario().withPlayers()
        .withTurnNumber(6)
        .withLandsOnBattlefield(1, "Forest", 5)
        .withCardInHand(1, spell)
        .apply { repeat(20) { withCardInLibrary(1, "Forest") } }
        .withCardOnBattlefield(2, "Leonin Arbiter")
        .withLandsOnBattlefield(2, "Plains", 3)
        .build()
        .advanceToPriority(1, Step.PRECOMBAT_MAIN)

    init {
        test("the AI frees its only blocker without exiling the card giving it flying") {
            val game = scenario().withPlayers()
                .withTurnNumber(6)
                .withActivePlayer(2)
                .withLifeTotal(1, 2)
                .withCardOnBattlefield(1, "Island")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardAttachedTo(2, "Lost in Thought", "Hill Giant")
                .withCardOnBattlefield(2, "Wind Drake")
                .withCardInGraveyard(1, "Wonder")
                .apply { repeat(3) { withCardInGraveyard(1, "Forest") } }
                .apply {
                    repeat(12) {
                        withCardInLibrary(1, "Forest")
                        withCardInLibrary(2, "Island")
                    }
                }
                .build()
                .advanceToDeclaration(2, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Wind Drake" to 1)).error shouldBe null
            game.advanceToPriority(1, Step.DECLARE_ATTACKERS)
            val paid = game.choice().shouldBeInstanceOf<IgnoreStaticEffect>()
            paid.exiledCards.toSet() shouldBe game.findCardsInGraveyard(1, "Forest").toSet()
            game.execute(paid).error shouldBe null
            game.advanceToDeclaration(1, Step.DECLARE_BLOCKERS)
            val block = game.choice().shouldBeInstanceOf<DeclareBlockers>()
            block.blockers[game.findPermanent("Hill Giant")!!] shouldBe listOf(game.findPermanent("Wind Drake")!!)
            game.execute(block).error shouldBe null
        }

        test("with Wood Elves in hand, the AI pays the Arbiter's {2} first") {
            val game = position("Wood Elves")
            game.choice().shouldBeInstanceOf<IgnoreStaticEffect>()
        }

        test("the {2} and Wood Elves then fetch a Forest") {
            val game = position("Wood Elves")
            game.letAiPlayOutMain()
            game.isOnBattlefield("Wood Elves") shouldBe true
            game.findAllPermanents("Forest").size shouldBe 6
        }

        test("a spell that never searches is cast without paying") {
            val game = position("Grizzly Bears")
            val cast = game.choice().shouldBeInstanceOf<CastSpell>()
            game.state.getEntity(cast.cardId)?.get<CardComponent>()?.name shouldBe "Grizzly Bears"
        }
    }
}

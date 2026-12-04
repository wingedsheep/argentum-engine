package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiCardRating
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.core.DeclareBlockers
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.m10.cards.PalaceGuard
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * "This creature can block any number of creatures" (Palace Guard) — `CanBlockAnyNumber` — reads
 * as extra blocking in draft and on the board, and in combat the AI spends the blocks it has.
 */
class BlockAnyNumberAiTest : FunSpec({
    test("blocking any number of creatures is recognized and priced") {
        CardIntentAnalyzer.analyze(PalaceGuard).tags shouldContain IntentTag.EXTRA_BLOCKING
        val rating = AiCardRating.of(PalaceGuard, listOf("M10"))
        rating.intent.unrecognised shouldBe false
        rating.board.parts.single { it.label == "Additional blocks" }.value shouldBeGreaterThan 0.0
    }

    test("Palace Guard blocks all three attackers to stop lethal damage") {
        val game = GameTestDriver().apply {
            registerCards(TestCards.all + PalaceGuard)
            initMirrorMatch(Deck.of("Forest" to 40))
            passPriorityUntil(Step.PRECOMBAT_MAIN)
            setLifeTotal(player2, 3)
        }
        val guard = game.putCreatureOnBattlefield(game.player2, "Palace Guard")
        val attackers = List(3) { game.putCreatureOnBattlefield(game.player1, "Llanowar Elves") }
        attackers.forEach(game::removeSummoningSickness)
        game.passPriorityUntil(Step.DECLARE_ATTACKERS)
        game.declareAttackers(game.player1, attackers, game.player2).error shouldBe null
        game.passPriorityUntil(Step.DECLARE_BLOCKERS)
        val legal = LegalActionEnumerator.create(game.cardRegistry).enumerate(game.state, game.player2)
            .single { it.actionType == "DeclareBlockers" }
        val action = AIPlayer.create(game.cardRegistry, game.player2)
            .chooseFrom(game.state, listOf(legal)).action as DeclareBlockers
        action.blockers[guard]?.toSet() shouldBe attackers.toSet()
        game.submit(action).error shouldBe null
    }
})

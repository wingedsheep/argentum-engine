package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiCardRating
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.core.DeclareBlockers
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mbs.cards.KembasLegion
import com.wingedsheep.mtg.sets.definitions.mrd.cards.Bonesplitter
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * "Can block an additional creature each combat for each Equipment attached to this creature"
 * (Kemba's Legion) — `CanBlockAdditionalForCreatureGroup.dynamicCount` — reads as extra blocking
 * in draft and on the board, and in combat the AI spends the blocks the live Equipment count gives.
 */
class DynamicExtraBlockingAiTest : FunSpec({
    test("a dynamic extra block is recognized and priced") {
        CardIntentAnalyzer.analyze(KembasLegion).tags shouldContain IntentTag.EXTRA_BLOCKING
        val rating = AiCardRating.of(KembasLegion, listOf("MBS"))
        rating.intent.unrecognised shouldBe false
        rating.board.parts.single { it.label == "Additional blocks" }.value shouldBeGreaterThan 0.0
    }

    test("an equipped Legion blocks both attackers to stop lethal damage") {
        val game = GameTestDriver().apply {
            registerCards(TestCards.all + KembasLegion + Bonesplitter)
            initMirrorMatch(Deck.of("Forest" to 40))
            passPriorityUntil(Step.PRECOMBAT_MAIN)
            setLifeTotal(player2, 2)
        }
        val legion = game.putCreatureOnBattlefield(game.player2, "Kemba's Legion")
        val equipment: EntityId = game.putPermanentOnBattlefield(game.player2, "Bonesplitter")
        game.replaceState(
            game.state
                .updateEntity(equipment) { it.with(AttachedToComponent(legion)) }
                .updateEntity(legion) { it.with(AttachmentsComponent(listOf(equipment))) }
        )
        val attackers = List(2) { game.putCreatureOnBattlefield(game.player1, "Llanowar Elves") }
        attackers.forEach(game::removeSummoningSickness)
        game.passPriorityUntil(Step.DECLARE_ATTACKERS)
        game.declareAttackers(game.player1, attackers, game.player2).error shouldBe null
        game.passPriorityUntil(Step.DECLARE_BLOCKERS)
        val legal = LegalActionEnumerator.create(game.cardRegistry).enumerate(game.state, game.player2)
            .single { it.actionType == "DeclareBlockers" }
        val action = AIPlayer.create(game.cardRegistry, game.player2)
            .chooseFrom(game.state, listOf(legal)).action as DeclareBlockers
        action.blockers[legion]?.toSet() shouldBe attackers.toSet()
        game.submit(action).error shouldBe null
    }
})

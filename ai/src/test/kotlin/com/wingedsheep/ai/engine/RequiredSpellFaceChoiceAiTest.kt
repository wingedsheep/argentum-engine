package com.wingedsheep.ai.engine

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "Cast it if able" (`chooseSpell(required = true)`) still lets the caster choose which spell a
 * split card is cast as. The AI answering "Choose which spell to cast" picks the half that helps
 * it, not the first one listed: Spelltwine's copy of Wear // Tear can only destroy the AI's own
 * Ornithopter as Wear, but the opponent's Glorious Anthem as Tear.
 */
class RequiredSpellFaceChoiceAiTest : ScenarioTestBase() {
    init {
        test("the AI casts the split half that hurts the opponent, not the first one listed") {
            val game = scenario()
                .withPlayers("AI", "Opponent")
                .withCardInHand(1, "Spelltwine")
                .withLandsOnBattlefield(1, "Island", 6)
                .withCardInGraveyard(1, "Wear // Tear")
                .withCardInGraveyard(2, "Shock")
                .withCardOnBattlefield(1, "Ornithopter")
                .withCardOnBattlefield(2, "Glorious Anthem")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val spelltwine = game.findCardsInHand(1, "Spelltwine").single()
            val wearTear = game.findCardsInGraveyard(1, "Wear // Tear").single()
            val shock = game.findCardsInGraveyard(2, "Shock").single()
            game.execute(CastSpell(game.player1Id, spelltwine, listOf(
                ChosenTarget.Card(wearTear, game.player1Id, Zone.GRAVEYARD),
                ChosenTarget.Card(shock, game.player2Id, Zone.GRAVEYARD),
            ))).error shouldBe null
            game.resolveStack()
            val order = game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            game.selectCards(order.options.filter {
                game.state.getEntity(it)?.get<CardComponent>()?.name == "Wear // Tear"
            }).error shouldBe null

            val face = game.state.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
            face.options shouldBe listOf("Wear", "Tear")
            val answer = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE)
                .respondToDecision(game.state, face)
                .shouldBeInstanceOf<OptionChosenResponse>()
            face.options[answer.optionIndex] shouldBe "Tear"
        }
    }
}

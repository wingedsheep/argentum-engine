package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.ChosenBody
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EntryCharacteristics
import com.wingedsheep.sdk.scripting.ModeOption
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * A creature that "becomes your choice of 5/1 or 1/5" is printed star/star. The draft heuristic used
 * to rate it as a 0/0; it is the better of its options ([ChosenBody]). And asked as the creature is
 * turned face up, the AI picks by the board each option leaves, not the first one offered.
 */
class ChosenBodyAiTest : ScenarioTestBase() {
    private val toughFirst = card("Chosen Body Test Shifter") {
        manaCost = "{2}{U}{U}"
        typeLine = "Creature — Shapeshifter"
        power = 0
        toughness = 0
        replacementEffect(
            EntersWithChoice(
                ChoiceType.MODE,
                modeOptions = listOf(
                    ModeOption("1/5", "1/5", becomes = EntryCharacteristics(1, 5)),
                    ModeOption("5/1", "5/1", becomes = EntryCharacteristics(5, 1)),
                ),
                alsoAsTurnedFaceUp = true,
            )
        )
        morph = "{2}{U}"
    }

    init {
        cardRegistry.register(toughFirst)

        test("the rated body is the best option, not the printed star/star") {
            val entity = cardRegistry.getCard("Aquamorph Entity")!!
            ChosenBody.of(entity) shouldBe EntryCharacteristics(5, 1)
            ChosenBody.of(cardRegistry.getCard("Grizzly Bears")!!) shouldBe null
            val blank = entity.copy(script = entity.script.copy(replacementEffects = emptyList()))
            LimitedCardRater.heuristicRate(entity) shouldBeGreaterThan LimitedCardRater.heuristicRate(blank)
        }

        test("asked as it is turned face up, the AI takes the bigger threat on an open board") {
            val game = scenario().withPlayers()
                .withCardInHand(1, toughFirst.name)
                .withLandsOnBattlefield(1, "Island", 6)
                .withCardInLibrary(1, "Island").withCardInLibrary(2, "Island")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val shifter = game.findCardsInHand(1, toughFirst.name).single()
            game.execute(CastSpell(game.player1Id, shifter, castFaceDown = true)).error shouldBe null
            game.resolveStack()
            game.execute(TurnFaceUp(game.player1Id, shifter)).error shouldBe null

            val decision = game.state.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
            for (profile in listOf(AiProfile.LIVE, AiProfile.CURRENT)) {
                val answer = AIPlayer.create(cardRegistry, game.player1Id, profile)
                    .respondToDecision(game.state, decision)
                    .shouldBeInstanceOf<OptionChosenResponse>()
                decision.options[answer.optionIndex] shouldBe "5/1"
            }
        }
    }
}

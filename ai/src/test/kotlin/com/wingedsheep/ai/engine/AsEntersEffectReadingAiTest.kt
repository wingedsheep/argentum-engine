package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.ChooseNumberDecision
import com.wingedsheep.engine.core.NumberChosenResponse
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.tsp.cards.Ixidron
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * An "as this permanent enters, …" replacement ([com.wingedsheep.sdk.scripting.OnEnterRun]) does
 * what an enters trigger would do, so the readers see its effect as one: what the card is for, its
 * draft heuristic, what it feeds — and, once the permanent is in play, something already done.
 */
class AsEntersEffectReadingAiTest : ScenarioTestBase() {

    private val bareBody = Ixidron.copy(name = "Bare Ixidron", script = Ixidron.script.copy(replacementEffects = emptyList()))

    private fun card(name: String) = cardRegistry.getCard(name)!!

    /** The answer of the profile live players face. */
    private fun TestGame.aiAnswer() =
        AIPlayer.create(cardRegistry, player1Id, AiProfile.LIVE).respondToDecision(state, state.pendingDecision!!)

    init {
        test("an as-enters mass turn-face-down reads as neutralizing removal") {
            CardIntentAnalyzer.analyze(Ixidron).tags shouldContain IntentTag.NEUTRALIZE
        }

        test("the draft heuristic prices the as-enters effect above the same body without it") {
            LimitedCardRater.heuristicRate(Ixidron) shouldBeGreaterThan LimitedCardRater.heuristicRate(bareBody)
        }

        test("the rating breakdown names the as-enters term, and its terms add up to the rating") {
            val explained = LimitedCardRater.explain(Ixidron)
            explained.heuristic.map { it.part } shouldContain "As it enters 1"
            explained.heuristicRating shouldBe (LimitedCardRater.heuristicRate(Ixidron) plusOrMinus 1e-9)
        }

        test("once in play the as-enters effect is behind it, but it counts for the turn it arrives") {
            CardIntentAnalyzer.analyzeInPlay(Ixidron).tags shouldNotContain IntentTag.NEUTRALIZE
            CardIntentAnalyzer.analyze(Ixidron).let { it.arrivalTags ?: it.tags } shouldContain IntentTag.NEUTRALIZE
        }

        test("Tibalt's emblem makes cards of what he exiles, in play too") {
            val tibalt = card("Valki, God of Lies").backFace!!
            CardIntentAnalyzer.analyze(tibalt).tags shouldContain IntentTag.DRAW
            CardIntentAnalyzer.analyzeInPlay(tibalt).tags shouldContain IntentTag.DRAW
        }

        test("an as-enters effect feeds the axes the same enters trigger would") {
            SynergyAxes.of(card("Dragon's Disciple")).feeds shouldContain SynergyAxis.PLUS_COUNTERS
            SynergyAxes.of(card("Monstrous War-Leech")).feeds shouldContain SynergyAxis.GRAVEYARD
            withClue("sacrificing any number of permanents is a sacrifice outlet; untapped Forests are not creatures") {
                SynergyAxes.of(card("Shimatsu the Bloodcloaked")).feeds shouldContain SynergyAxis.DEATH
                SynergyAxes.of(card("Wood Elemental")).feeds shouldNotContain SynergyAxis.DEATH
            }
        }

        test("ward granted to a group is a shield over it, as a granted keyword is") {
            CardIntentAnalyzer.analyze(card("Dragon's Disciple")).tags shouldContain IntentTag.PROTECTION
        }

        test("a behold's payoff is priced and fed, discounted for needing the card to show") {
            val sarkhan = card("Sarkhan, Dragon Ascendant")
            SynergyAxes.of(sarkhan).feeds shouldContain SynergyAxis.TOKENS
            val unpaid = sarkhan.copy(name = "Sarkhan without his Treasure", script = sarkhan.script.copy(triggeredAbilities = sarkhan.script.triggeredAbilities.drop(1)))
            LimitedCardRater.heuristicRate(sarkhan) shouldBeGreaterThan LimitedCardRater.heuristicRate(unpaid)
        }

        test("the AI reveals a Goblin so Auntie's Hovel enters untapped") {
            val game = scenario().withPlayers("AI", "Opponent")
                .withCardInHand(1, "Auntie's Hovel")
                .withCardInHand(1, "Raging Goblin")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.execute(PlayLand(game.player1Id, game.findCardsInHand(1, "Auntie's Hovel").single())).error shouldBe null
            game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            game.aiAnswer().shouldBeInstanceOf<CardsSelectedResponse>().selectedCards shouldHaveSize 1
        }

        test("of several Goblins to reveal, the AI shows the one it wants least") {
            val game = scenario().withPlayers("AI", "Opponent")
                .withCardInHand(1, "Auntie's Hovel")
                .withCardInHand(1, "Siege-Gang Commander")
                .withCardInHand(1, "Raging Goblin")
                .withLandsOnBattlefield(1, "Mountain", 5)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.execute(PlayLand(game.player1Id, game.findCardsInHand(1, "Auntie's Hovel").single())).error shouldBe null
            game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().options shouldHaveSize 2
            game.aiAnswer().shouldBeInstanceOf<CardsSelectedResponse>().selectedCards shouldBe
                game.findCardsInHand(1, "Raging Goblin")
        }

        test("the AI beholds a Dragon it controls rather than reveal one from its hand") {
            val game = scenario().withPlayers("AI", "Opponent")
                .withCardInHand(1, "Sarkhan, Dragon Ascendant")
                .withCardInHand(1, "Shivan Dragon")
                .withCardOnBattlefield(1, "Dragon Hatchling")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Sarkhan, Dragon Ascendant").error shouldBe null
            game.resolveStack()
            game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().options shouldHaveSize 2
            game.aiAnswer().shouldBeInstanceOf<CardsSelectedResponse>().selectedCards shouldBe
                listOf(game.findPermanent("Dragon Hatchling")!!)
        }

        test("the AI beholds a Dragon for Dragon's Disciple's counter") {
            val game = scenario().withPlayers("AI", "Opponent")
                .withCardInHand(1, "Dragon's Disciple")
                .withCardInHand(1, "Shivan Dragon")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Dragon's Disciple").error shouldBe null
            game.resolveStack()
            game.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            game.aiAnswer().shouldBeInstanceOf<CardsSelectedResponse>().selectedCards shouldHaveSize 1
        }

        test("the AI pays life for Nameless Race rather than let it die as a 0/0") {
            val game = scenario().withPlayers("AI", "Opponent")
                .withCardInHand(1, "Nameless Race")
                .withLandsOnBattlefield(1, "Swamp", 4)
                .withCardOnBattlefield(2, "Savannah Lions")
                .withCardOnBattlefield(2, "Serra Angel")
                .withCardInGraveyard(2, "Disenchant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Nameless Race").error shouldBe null
            game.resolveStack()
            game.state.pendingDecision.shouldBeInstanceOf<ChooseNumberDecision>()
            game.aiAnswer().shouldBeInstanceOf<NumberChosenResponse>().number shouldBeGreaterThan 0
        }
    }
}

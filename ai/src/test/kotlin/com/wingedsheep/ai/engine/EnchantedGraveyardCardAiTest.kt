package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.TargetsResponse
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Spellweaver Volute enchants an instant card in a graveyard and copies it for us to cast, then
 * exiles it and moves to another. The enchanted card is fuel whoever owns it, so the AI wants the
 * best instant in any graveyard — as it casts the Aura and again at each move — and the exile is no
 * removal. Read as "exile enchanted permanent", the slot took a curse's ranking and the Aura was
 * valued as repeatable removal.
 */
class EnchantedGraveyardCardAiTest : ScenarioTestBase() {

    private val volute by lazy { cardRegistry.requireCard("Spellweaver Volute") }

    private fun TestGame.nameOf(id: EntityId) = state.getEntity(id)?.get<CardComponent>()?.name

    init {
        test("the enchant slot is a gift taken from any graveyard, and the exile is not removal") {
            TargetPolarityAnalyzer.forSpell(volute) shouldBe listOf(TargetPolarity.BENEFICIAL)
            TargetPolarityAnalyzer.takenSlotsForSpell(volute) shouldBe setOf(0)
            val tags = CardIntentAnalyzer.analyze(volute).tags
            tags shouldNotContain IntentTag.REMOVAL
            tags shouldNotContain IntentTag.EXILE_REMOVAL
        }

        test("the AI enchants the best instant, casts its copy, and moves to the next best one in their graveyard") {
            val game = scenario()
                .withPlayers()
                .withTurnNumber(8)
                .withActivePlayer(1)
                .withLandsOnBattlefield(1, "Island", 6)
                .withLandsOnBattlefield(1, "Mountain", 4)
                .withCardInHand(1, "Spellweaver Volute")
                .withCardInHand(1, "Lava Spike")
                .withCardInGraveyard(1, "Shock")
                .withCardInGraveyard(2, "Searing Wind")
                .withCardInGraveyard(1, "Healing Salve")
                .withCardInGraveyard(2, "Opportunity")
                .withCardInLibrary(1, "Island").withCardInLibrary(1, "Island")
                .withCardInLibrary(1, "Island").withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .build()
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)
            val ai = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE)

            val cast = GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id)
                .first { (it.action as? CastSpell)?.let { c -> game.nameOf(c.cardId) } == "Spellweaver Volute" }
            val filled = TargetSelection.fillHeuristically(
                game.state, cast, game.player1Id, fillPartialRequirements = true,
                intents = IntentCatalog.of(cardRegistry), polarityFromEffect = true,
            ) as CastSpell
            val first = (filled.targets.single() as ChosenTarget.Card).cardId
            withClue("an eight-mana instant is the best one to cast for free") { game.nameOf(first) shouldBe "Searing Wind" }

            game.execute(filled).error shouldBe null
            game.resolveStack()
            game.castSpellTargetingPlayer(1, "Lava Spike", 2).error shouldBe null
            game.resolveStack()

            val may = game.state.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
            val yes = ai.respondToDecision(game.state, may).shouldBeInstanceOf<YesNoResponse>()
            yes.choice shouldBe true
            game.submitDecision(yes).error shouldBe null
            game.selectTargets(listOf(game.player2Id)).error shouldBe null

            val host = game.state.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
            val picked = ai.respondToDecision(game.state, host).shouldBeInstanceOf<TargetsResponse>()
                .selectedTargets.values.flatten().single()
            game.nameOf(picked) shouldBe "Opportunity"
        }
    }
}

package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils.toEntityId
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Searches of another player's zones that cost them what is found:
 *
 * - "Search target opponent's library for up to three creature cards and put them into their
 *   graveyard" (Life's Finale), "search target player's library for up to five cards and exile them"
 *   (Supreme Inquisitor): the player slot is HARMFUL.
 * - "Choose target card in a graveyard … search its owner's graveyard, hand, and library for any
 *   number of cards with the same name … and exile them" (Surgical Extraction): the player is the
 *   target card's owner, so the card slot is HARMFUL, and the hand it strips reads as DISCARD — as
 *   does "then that player discards a card" beside a bounce (Recoil), whose slot stays two-sided.
 */
class LibrarySearchLossReadingAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    private fun card(name: String) = cardRegistry.requireCard(name)

    private fun TestGame.cast(name: String) = GameSimulator(cardRegistry).getLegalActions(state, player1Id)
        .first { action ->
            (action.action as? CastSpell)?.let { state.getEntity(it.cardId)?.get<CardComponent>()?.name } == name
        }

    init {
        test("cards searched out of a player's library and binned or exiled are that player's loss") {
            TargetPolarityAnalyzer.forSpell(card("Life's Finale")) shouldBe listOf(TargetPolarity.HARMFUL)
            val inquisitor = card("Supreme Inquisitor")
            TargetPolarityAnalyzer.forAbility(inquisitor, inquisitor.script.activatedAbilities.single()) shouldBe
                listOf(TargetPolarity.HARMFUL)
            for (name in listOf("Life's Finale", "Supreme Inquisitor")) {
                withClue(name) { AiReadingAudit.read(card(name)).readFully shouldBe true }
            }
        }

        test("a card cast for free out of the target opponent's library is that opponent's loss") {
            // Knowledge Exploitation: "search target opponent's library for an instant or sorcery
            // card. You may cast that card without paying its mana cost."
            TargetPolarityAnalyzer.forSpell(card("Knowledge Exploitation")) shouldBe listOf(TargetPolarity.HARMFUL)
            AiReadingAudit.read(card("Knowledge Exploitation")).readFully shouldBe true
        }

        test("Supreme Inquisitor is not turned on our own library when the opponent can't be targeted") {
            val game = scenario()
                .withPlayers()
                .withActivePlayer(1)
                .withCardOnBattlefield(1, "Supreme Inquisitor")
                .apply { repeat(4) { withCardOnBattlefield(1, "Fugitive Wizard") } }
                .withCardOnBattlefield(2, "Leyline of Sanctity")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .build()
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)
            val inquisitor = game.findPermanent("Supreme Inquisitor")!!
            val action = GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id)
                .first { (it.action as? ActivateAbility)?.sourceId == inquisitor }

            TargetSelection.aimsOnlyAtTheWrongSide(game.state, action, game.player1Id, intents) shouldBe true
        }

        test("a search of the target card's owner's hand, graveyard and library is disruption aimed at them") {
            val surgical = card("Surgical Extraction")
            TargetPolarityAnalyzer.forSpell(surgical) shouldBe listOf(TargetPolarity.HARMFUL)
            CardIntentAnalyzer.analyze(surgical).tags shouldContain IntentTag.DISCARD
            AiReadingAudit.read(surgical).readFully shouldBe true
        }

        test("a bounce whose owner then discards reads as discard and keeps both sides open") {
            CardIntentAnalyzer.analyze(card("Recoil")).tags shouldContain IntentTag.DISCARD
            TargetPolarityAnalyzer.forSpell(card("Recoil")) shouldBe listOf(TargetPolarity.FLEXIBLE)
        }

        test("Surgical Extraction names a card in the opponent's graveyard, not our better one") {
            val game = scenario()
                .withPlayers()
                .withActivePlayer(1)
                .withCardInHand(1, "Surgical Extraction")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withCardInGraveyard(1, "Serra Angel")
                .withCardInGraveyard(2, "Grizzly Bears")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .build()
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)

            val filled = TargetSelection.fillHeuristically(
                game.state, game.cast("Surgical Extraction"), game.player1Id, fillPartialRequirements = true,
                intents = intents, polarityFromEffect = true,
            ) as CastSpell

            game.state.getEntity(filled.targets.single().toEntityId())?.get<CardComponent>()?.name shouldBe "Grizzly Bears"
        }

        test("Surgical Extraction is not spent on our own graveyard") {
            val game = scenario()
                .withPlayers()
                .withActivePlayer(1)
                .withCardInHand(1, "Surgical Extraction")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withCardInGraveyard(1, "Serra Angel")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .build()
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)

            TargetSelection.aimsOnlyAtTheWrongSide(game.state, game.cast("Surgical Extraction"), game.player1Id, intents) shouldBe true
        }
    }
}

package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Two Worldwake readings.
 *
 * The Zendikons ("Enchanted land is a 2/2 blue Elemental creature with flying. It's still a land.
 * When enchanted land dies, return that card to its owner's hand.") animate the land they enchant
 * with an [com.wingedsheep.sdk.scripting.AnimateLandGroup] — a creature handed to the land's
 * controller — and their dies trigger regrows that land card from the graveyard. Unread, the
 * animation left the enchant slot to the bare dies-trigger move, which read as a bounce: Removal,
 * aimed at an opponent's land.
 *
 * Thada Adel, Acquisitor searches the damaged player's library for an artifact, exiles it, and lets
 * us play it until end of turn — a card taken from their deck for us to cast.
 */
class ZendikonAndStolenArtifactReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name) ?: error("$name is not registered")

    init {
        test("a Zendikon is a gift to its land's controller, and its dies trigger is recursion, not removal") {
            for (name in listOf("Wind Zendikon", "Guardian Zendikon")) {
                withClue("$name: animating the enchanted land hands its controller a creature") {
                    TargetPolarityAnalyzer.forSpell(card(name)) shouldBe listOf(TargetPolarity.BENEFICIAL)
                }
                val tags = CardIntentAnalyzer.analyze(card(name)).tags
                withClue("$name: returning the dead land card is recursion") {
                    tags shouldNotContain IntentTag.REMOVAL
                    tags shouldContain IntentTag.RECURSION
                }
                val reading = AiReadingAudit.read(card(name))
                withClue("$name: $reading") { reading.readFully shouldBe true }
            }
        }

        test("Wind Zendikon animates our own land, not the opponent's") {
            val game = scenario()
                .withPlayers()
                .withTurnNumber(4)
                .withActivePlayer(1)
                .withLandsOnBattlefield(1, "Island", 2)
                .withLandsOnBattlefield(2, "Island", 2)
                .withCardInHand(1, "Wind Zendikon")
                .withCardInLibrary(1, "Island")
                .withCardInLibrary(2, "Island")
                .build()
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)

            val zendikon = game.state.getZone(game.player1Id, Zone.HAND)
                .single { game.state.getEntity(it)?.get<CardComponent>()?.name == "Wind Zendikon" }
            val cast = GameSimulator(cardRegistry).getLegalActions(game.state, game.player1Id)
                .first { (it.action as? CastSpell)?.cardId == zendikon }

            val filled = TargetSelection.fillHeuristically(
                game.state, cast, game.player1Id, fillPartialRequirements = true,
                intents = IntentCatalog.of(cardRegistry), polarityFromEffect = true,
            ) as CastSpell

            val host = (filled.targets.single() as ChosenTarget.Permanent).entityId
            withClue("the Zendikon makes its land a 2/2 flier for the land's controller, so the land is ours") {
                game.state.projectedState.getController(host) shouldBe game.player1Id
            }
        }

        test("Thada Adel's stolen artifact, playable this turn, reads as a tutor out of their deck") {
            CardIntentAnalyzer.analyze(card("Thada Adel, Acquisitor")).tags shouldContain IntentTag.TUTOR
            val reading = AiReadingAudit.read(card("Thada Adel, Acquisitor"))
            withClue("Thada Adel, Acquisitor: $reading") { reading.readFully shouldBe true }
        }
    }
}

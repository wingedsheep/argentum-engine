package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCyclingToCardsInHand
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * `GrantCyclingToCardsInHand` — "Each creature card in your hand has cycling" (Rhet-Tomb Mystic),
 * "Each Sliver card in each player's hand has slivercycling" (Homing Sliver) — turns dead draws into
 * other cards. Unread, both were "abilities not recognised" and rated as their bodies alone.
 */
class HandCyclingGrantReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    private fun granter(filter: GameObjectFilter, players: Player, cycling: KeywordAbility.Cycling?): CardDefinition =
        card("Test Cycling Granter") {
            manaCost = "{2}{U}"
            typeLine = "Creature — Wizard"
            power = 2
            toughness = 2
            if (cycling != null) staticAbility { ability = GrantCyclingToCardsInHand(filter, cycling, players) }
        }

    init {
        test("granted cycling is card selection, never card advantage; granted typecycling is a tutor") {
            val mystic = CardIntentAnalyzer.analyze(card("Rhet-Tomb Mystic")).tags
            mystic shouldContain IntentTag.CARD_SELECTION
            mystic shouldNotContain IntentTag.DRAW
            CardIntentAnalyzer.analyze(card("Homing Sliver")).tags shouldContain IntentTag.TUTOR
        }

        test("a grant to every player is a symmetric rule unless it names our creature type") {
            val cycling = KeywordAbility.cycling("{1}{U}")
            val symmetric = CardIntentAnalyzer.analyze(granter(GameObjectFilter.Creature, Player.Each, cycling)).tags
            symmetric shouldContain IntentTag.SYMMETRIC_RULE
            symmetric shouldNotContain IntentTag.CARD_SELECTION
            CardIntentAnalyzer.analyze(granter(GameObjectFilter.Creature, Player.EachOpponent, cycling)).tags
                .shouldNotContain(IntentTag.CARD_SELECTION)
        }

        test("the draft heuristic pays for the grant, more for the one that fetches") {
            val plain = LimitedCardRater.rate(granter(GameObjectFilter.Creature, Player.You, null))
            val draws = LimitedCardRater.rate(granter(GameObjectFilter.Creature, Player.You, KeywordAbility.cycling("{2}")))
            val fetches = LimitedCardRater.rate(
                granter(GameObjectFilter.Creature, Player.You, KeywordAbility.typecycling("Wizard", "{2}"))
            )
            withClue("cycling grant") { draws shouldBeGreaterThan plain }
            withClue("typecycling grant") { fetches shouldBeGreaterThan draws }
        }

        test("a grant to one kind of card asks the deck for that kind") {
            val asks = SynergyAxes.of(granter(GameObjectFilter.Artifact, Player.You, KeywordAbility.cycling("{2}"))).asks
            asks.any { SynergyAxes.of(card("Bonesplitter")).answers(it) } shouldBe true
            asks.any { SynergyAxes.of(card("Grizzly Bears")).answers(it) } shouldBe false
        }
    }
}

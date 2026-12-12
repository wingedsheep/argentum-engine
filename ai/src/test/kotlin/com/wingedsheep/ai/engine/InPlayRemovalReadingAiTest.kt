package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe

/**
 * What a permanent already on the battlefield can still answer.
 *
 * - An ability activated only from another zone ("{1}{W}, Discard this card: it deals 4 damage to
 *   target attacking or blocking creature", Gideon's Memorial) is gone once the card is in play.
 *   Read whole, it made the Memorial "repeatable removal" (4.0), the most valuable thing a
 *   noncreature permanent can be, above a repeatable tapper.
 * - "Discard a card: draw a card" (Murmuring Volume, Solitary Cell) trades card for card: a filter,
 *   not the repeatable card draw (3.0) it read as.
 * - "Whenever equipped creature attacks, you may sacrifice this Equipment. If you do, it deals 2
 *   damage to any target" (Throwing Knife) answers once: its equip recurs, its removal doesn't.
 * - "When the last time counter is removed from this card while it's exiled" (Riftmarked Knight) can't
 *   happen again once the creature is on the battlefield.
 * - Exiling a permanent *you control* (Identity Echo's polymorph) takes away our own creature: the
 *   price of what follows, not removal.
 */
class InPlayRemovalReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("on the battlefield, a spent channel artifact is worth less to the evaluator than an Icy Manipulator") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Gideon's Memorial")
                .withCardOnBattlefield(2, "Icy Manipulator")
                .build()
            val intents = IntentCatalog.of(cardRegistry)
            fun value(name: String): Double {
                val id = game.findPermanent(name)!!
                val component = game.state.getEntity(id)!!.get<CardComponent>()!!
                return BoardPresence.permanentValue(
                    game.state, game.state.projectedState, id, component, intents, AiProfile.LIVE.creatureValuation,
                )
            }
            withClue("Gideon's Memorial's discard ability works only from the hand: in play it is a token anthem, no removal") {
                value("Gideon's Memorial") shouldBeLessThan value("Icy Manipulator")
            }
        }

        test("a trigger that functions only in exile is neither repeatable nor worth anything once the creature is in play") {
            val knight = card("Riftmarked Knight")
            CardIntentAnalyzer.analyze(knight).let {
                it.tags shouldContain IntentTag.TOKEN_MAKER
                it.repeatableTags shouldNotContain IntentTag.TOKEN_MAKER
                it.repeatable shouldBe false
            }
            CardIntentAnalyzer.analyzeInPlay(knight).tags shouldNotContain IntentTag.TOKEN_MAKER
        }

        test("an Equipment that sacrifices itself to deal its damage is one-shot removal, not repeatable") {
            val knife = CardIntentAnalyzer.analyzeInPlay(card("Throwing Knife"))
            knife.tags shouldContain IntentTag.REMOVAL
            knife.repeatableTags shouldNotContain IntentTag.REMOVAL
            withClue("priced below the 4.0 repeatable-removal rung") { knife.staticPriorValue shouldBeLessThan 3.5 }
            val game = scenario().withPlayers()
                .withCardOnBattlefield(2, "Throwing Knife")
                .withCardOnBattlefield(2, "Icy Manipulator")
                .build()
            val intents = IntentCatalog.of(cardRegistry)
            fun value(name: String): Double {
                val id = game.findPermanent(name)!!
                val component = game.state.getEntity(id)!!.get<CardComponent>()!!
                return BoardPresence.permanentValue(
                    game.state, game.state.projectedState, id, component, intents, AiProfile.LIVE.creatureValuation,
                )
            }
            value("Throwing Knife") shouldBeLessThan value("Icy Manipulator")
        }

        test("a sacrifice-to-pay removal permanent is one-shot removal, granted or printed") {
            CardIntentAnalyzer.analyzeInPlay(card("Seal of Doom")).staticPriorValue shouldBe 1.0
            // The Torch's equip and evasion grant still price it like any Equipment (1.5) — below removal's 3.5.
            val torch = CardIntentAnalyzer.analyzeInPlay(card("Blazing Torch"))
            torch.spentTags shouldContain IntentTag.REMOVAL
            torch.repeatableTags shouldNotContain IntentTag.REMOVAL
            torch.staticPriorValue shouldBeLessThan 3.5
        }

        test("repeatable removal stays repeatable: a granted ping, and a trigger read through its captured stand-in") {
            for (name in listOf("Viridian Longbow", "Godsend")) {
                withClue(name) { CardIntentAnalyzer.analyzeInPlay(card(name)).staticPriorValue shouldBe 4.0 }
            }
        }

        test("a sacrifice behind a condition doesn't make the trigger single-use") {
            for (name in listOf("Ordeal of Nylea", "Decree of Silence")) {
                val intent = CardIntentAnalyzer.analyzeInPlay(card(name))
                withClue(name) {
                    intent.repeatable shouldBe true
                    intent.spentTags shouldBe emptySet()
                }
            }
        }

        test("an ability activated only from the hand gives a permanent in play no removal prior") {
            val memorial = CardIntentAnalyzer.analyzeInPlay(card("Gideon's Memorial"))
            memorial.repeatable shouldBe false
            memorial.staticPriorValue shouldBeLessThan 3.5
        }

        test("exiling a permanent we control is not removal") {
            val echo = CardIntentAnalyzer.analyze(card("Identity Echo"))
            echo.tags shouldNotContain IntentTag.REMOVAL
            echo.tags shouldNotContain IntentTag.EXILE_REMOVAL
            CardIntentAnalyzer.analyzeInPlay(card("Identity Echo")).staticPriorValue shouldBeLessThan 3.5
        }

        test("discarding a card to draw a card is card selection, not a card-draw engine") {
            for (name in listOf("Murmuring Volume", "Solitary Cell")) {
                val intent = CardIntentAnalyzer.analyzeInPlay(card(name))
                withClue(name) {
                    intent.tags shouldNotContain IntentTag.DRAW
                    intent.tags shouldContain IntentTag.CARD_SELECTION
                    intent.staticPriorValue shouldBeLessThan 3.0
                    SynergyAxes.of(card(name)).feeds shouldContain SynergyAxis.GRAVEYARD
                }
            }
        }

        test("exiling a creature we control and returning it under our control is a blink, not removal") {
            for (name in listOf("Cloudshift", "Nephalia Smuggler", "Thassa, Deep-Dwelling", "Don & Leo, Problem Solvers")) {
                val tags = CardIntentAnalyzer.analyze(card(name)).tags
                withClue(name) {
                    tags shouldNotContain IntentTag.REMOVAL
                    tags shouldContain IntentTag.PROTECTION
                }
            }
        }
    }
}

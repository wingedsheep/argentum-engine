package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiCardRating
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.DeckSynergy
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe

/**
 * What an "All Slivers have …" card does for the deck playing it. Each of these was "abilities not
 * recognised", so a Sliver lord was drafted as a plain body, and Hivestone as a blank artifact.
 */
class SliverGrantReadingAiTest : ScenarioTestBase() {
    private fun card(name: String) = cardRegistry.getCard(name)!!
    private fun tags(name: String) = CardIntentAnalyzer.analyze(card(name)).tags
    private fun read(name: String) = SynergyAxes.of(card(name))

    init {
        test("an ability or type change given to every Sliver is recognised as what it does") {
            mapOf(
                "Dementia Sliver" to IntentTag.DISCARD,
                "Mindlash Sliver" to IntentTag.DISCARD,
                "Mindwhip Sliver" to IntentTag.DISCARD,
                "Ghostflame Sliver" to IntentTag.RECOLOR,
                "Hivestone" to IntentTag.TRIBAL_ENABLER,
            ).forEach { (name, tag) ->
                withClue(name) {
                    tags(name) shouldContain tag
                    AiCardRating.of(card(name), listOf("TSP")).intent.unrecognised shouldBe false
                }
            }
        }

        test("a trigger that grows each creature of ours holding it is a combat enhancement") {
            tags("Dionus, Elvish Archdruid") shouldContain IntentTag.COMBAT_ENHANCEMENT
        }

        test("a self-growing trigger given to every Sliver reads as a combat enhancement that feeds +1/+1 counters") {
            listOf("Fungus Sliver", "Vampiric Sliver").forEach { name ->
                withClue(name) {
                    tags(name) shouldContain IntentTag.COMBAT_ENHANCEMENT
                    AiCardRating.of(card(name), listOf("TSP")).intent.unrecognised shouldBe false
                    read(name).feeds shouldContain SynergyAxis.PLUS_COUNTERS
                }
            }
        }

        test("a lord that gives our creatures a repeatable draw is worth more in play than its body") {
            fun prior(name: String) = CardIntentAnalyzer.analyzeInPlay(card(name)).staticPriorValue
            val body = prior("Grizzly Bears")
            prior("Opaline Sliver") shouldBe body + 1.0
            prior("Ingenious Infiltrator") shouldBe body + 1.0
            withClue("the same trigger printed on one creature") { prior("Warden of the Woods") shouldBe body + 1.0 }
            withClue("a draw each Sliver makes only as it enters is spent") { prior("Dormant Sliver") shouldBe body }
        }

        test("a lord that gives our creatures repeatable removal is priced as the removal engine it is") {
            fun prior(name: String) = CardIntentAnalyzer.analyzeInPlay(card(name)).staticPriorValue
            val body = prior("Grizzly Bears")
            withClue("the same ability printed on one creature") { prior("Psionic Entity") shouldBe body + 1.5 }
            prior("Psionic Sliver") shouldBe body + 1.5
            prior("Titan of Eternal Fire") shouldBe body + 1.5
            withClue("an answer each Sliver makes once, by dying for it") { prior("Necrotic Sliver") shouldBe body }
        }

        test("a lord that gives our creatures a repeatable draw activation is the draw engine") {
            cardRegistry.register(com.wingedsheep.sdk.dsl.card("Test Scholar Sliver") {
                manaCost = "{2}{U}"; typeLine = "Creature — Sliver"; power = 2; toughness = 2
                staticAbility {
                    ability = GrantActivatedAbility(
                        ability = grantedActivatedAbility {
                            cost = Costs.Tap
                            effect = Effects.DrawCards(1)
                        },
                        filter = GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.SLIVER)),
                    )
                }
            })
            fun prior(name: String) = CardIntentAnalyzer.analyzeInPlay(card(name)).staticPriorValue
            prior("Test Scholar Sliver") shouldBe prior("Grizzly Bears") + 1.0
        }

        test("a card that only changes its own colors or one host's type rewrites nothing board-wide") {
            tags("Ghostfire") shouldNotContain IntentTag.RECOLOR
            tags("Angelic Armaments") shouldNotContain IntentTag.TRIBAL_ENABLER
            tags("Dismiss into Dream") shouldNotContain IntentTag.TRIBAL_ENABLER
        }

        test("Hivestone wants a Sliver payoff beside creatures that aren't Slivers, and no other tribe's") {
            val hivestone = read("Hivestone")
            hivestone.grantedTribes shouldBe setOf(Subtype.SLIVER)
            fun fed(vararg names: String) = DeckSynergy.fedShare(hivestone, DeckSynergy.counts(names.map(::read) + hivestone))

            fed("Dementia Sliver", "Grizzly Bears", "Grizzly Bears") shouldBe 0.4
            fed("Goblin King", "Grizzly Bears", "Grizzly Bears") shouldBe 0.0
            fed("Grizzly Bears", "Grizzly Bears") shouldBe 0.0
            fed("Dementia Sliver", "Plague Sliver") shouldBe 0.0
        }

        test("Plague Sliver burdens the Slivers beside it rather than asking for them") {
            val plague = read("Plague Sliver")
            plague.tribesRewarded shouldNotContain Subtype.SLIVER
            plague.punishes.keys shouldBe setOf(Subtype.SLIVER)
            fun punishment(vararg names: String) =
                DeckSynergy.punishment(plague, DeckSynergy.counts(names.map(::read) + plague))
            punishment("Grizzly Bears") shouldBe 0.0
            punishment("Dementia Sliver") shouldBeGreaterThan 0.0
        }

        test("shutting creatures off for one turn rates below removal") {
            fun spell(name: String) = LimitedCardRater.explain(card(name)).heuristic
                .filter { it.part.startsWith("Spell") }.sumOf { it.value }
            spell("Sudden Spoiling") shouldBe 1.0
            spell("Sudden Spoiling") shouldBeLessThan spell("Murder")
        }
    }
}

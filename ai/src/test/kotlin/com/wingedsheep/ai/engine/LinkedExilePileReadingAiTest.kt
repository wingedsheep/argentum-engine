package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantMayCastFromLinkedExile
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

/**
 * "Exile the top cards of a library" into a pile linked to the permanent, beside the card's own
 * "you may cast spells from among cards exiled with this" ([GrantMayCastFromLinkedExile]): the
 * impulse draw split across two abilities. The pile it can cast from on later turns is card draw;
 * one cast for free on the turn the cards arrive (Maralen, Fae Ascendant) is a free spell.
 *
 * The decision it changes: the effect heuristic behind a draft pick now pays for the exile — before,
 * Theater of Horrors rated the same with or without the grant that makes its upkeep exile a card.
 */
class LinkedExilePileReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.requireCard(name)
    private fun tags(name: String) = CardIntentAnalyzer.analyze(card(name)).tags

    init {
        test("an exile into a pile its card may cast from on later turns reads as card draw") {
            for (name in listOf("Theater of Horrors", "Rona, Disciple of Gix", "Colfenor's Plans")) {
                withClue("$name banks the exiled cards to cast later") { tags(name) shouldContain IntentTag.DRAW }
            }
        }

        test("a pile cast from for free only the turn it is filled reads as a free spell, not a draw") {
            withClue("Maralen casts one exiled card this turn without paying its cost") {
                tags("Maralen, Fae Ascendant") shouldContain IntentTag.FREE_SPELL
                tags("Maralen, Fae Ascendant") shouldNotContain IntentTag.DRAW
            }
        }

        test("the cards built on it read fully") {
            for (name in listOf("Maralen, Fae Ascendant", "Theater of Horrors", "Rona, Disciple of Gix", "Colfenor's Plans")) {
                val reading = AiReadingAudit.read(card(name))
                withClue("$name: $reading") { reading.readFully shouldBe true }
            }
        }

        test("a pile stocked off our own library top and handed back to us reads as card draw") {
            // Bomat Courier: "whenever this attacks, exile the top card of your library face down …
            // sacrifice this: put all cards exiled with this into their owners' hands" — our cards.
            val bomat = card("Bomat Courier")
            withClue("the attack exile banks a card and the sacrifice cashes the bank") { tags("Bomat Courier") shouldContain IntentTag.DRAW }
            for (ability in bomat.script.triggeredAbilities.map { it.effect } + bomat.script.activatedAbilities.map { it.effect }) {
                withClue("each half reads as the draw: $ability") {
                    CardIntentAnalyzer.analyzeEffect(ability, pileCast = CardIntentAnalyzer.pileCastTags(listOf(bomat.script))).tags shouldContain IntentTag.DRAW
                }
            }
            val reading = AiReadingAudit.read(bomat)
            withClue("Bomat Courier: $reading") { reading.readFully shouldBe true }
        }

        test("a pile stocked off every library top and put onto the battlefield reads as free permanents") {
            // Pyxis of Pandemonium: "{T}: Each player exiles the top card of their library face down …
            // sacrifice this: each player … puts all permanent cards among them onto the battlefield."
            val pyxis = card("Pyxis of Pandemonium")
            val pileCast = CardIntentAnalyzer.pileCastTags(listOf(pyxis.script))
            withClue("our share of the pile enters without its mana cost being paid") { pileCast shouldContain IntentTag.FREE_SPELL }
            for (ability in pyxis.script.activatedAbilities.map { it.effect }) {
                withClue("each half reads as the free permanent: $ability") {
                    CardIntentAnalyzer.analyzeEffect(ability, pileCast = pileCast).tags shouldContain IntentTag.FREE_SPELL
                }
            }
            val reading = AiReadingAudit.read(pyxis)
            withClue("Pyxis of Pandemonium: $reading") { reading.readFully shouldBe true }
            withClue("a pile filled by targeted exiles is not a library bank (Endless Sands)") {
                CardIntentAnalyzer.pileCastTags(listOf(card("Endless Sands").script)) shouldNotContain IntentTag.FREE_SPELL
            }
        }

        test("every way of filling and cashing an own-library pile reads as the draw") {
            // Asmodeus fills it by replacing our draws, Knowledge Vault cashes it behind a sacrifice,
            // Moonring Mirror swaps our hand through it, Expert-Level Safe cashes it on a matched guess.
            for (name in listOf("Asmodeus the Archfiend", "Knowledge Vault", "Moonring Mirror", "Expert-Level Safe")) {
                withClue(name) { tags(name) shouldContain IntentTag.DRAW }
                val reading = AiReadingAudit.read(card(name))
                withClue("$name: $reading") { reading.readFully shouldBe true }
            }
        }

        test("a card we search out of an opponent's library to play reads as a tutor aimed at them") {
            withClue("Praetor's Grasp") { tags("Praetor's Grasp") shouldContain IntentTag.TUTOR }
            TargetPolarityAnalyzer.forSpell(card("Praetor's Grasp")) shouldBe listOf(TargetPolarity.HARMFUL)
            val reading = AiReadingAudit.read(card("Praetor's Grasp"))
            withClue("Praetor's Grasp: $reading") { reading.readFully shouldBe true }
            withClue("a library searched only to strip it finds us nothing") {
                tags("Supreme Inquisitor") shouldNotContain IntentTag.TUTOR
            }
        }

        test("turning the source's own pile face up in place needs no intent of its own") {
            // The Creation of Avacyn II: "Turn the exiled card face up. If it's a creature card, you
            // lose life equal to its mana value." The tutor is read at chapter I; II only shows it.
            val reading = AiReadingAudit.read(card("The Creation of Avacyn"))
            withClue("The Creation of Avacyn: $reading") { reading.readFully shouldBe true }
        }

        test("the draft heuristic pays for the exile the pile grant turns into a card") {
            val theater = card("Theater of Horrors")
            val withoutGrant = theater.copy(
                script = theater.script.copy(
                    staticAbilities = theater.script.staticAbilities.filterNot {
                        ((it as? ConditionalStaticAbility)?.ability ?: it) is GrantMayCastFromLinkedExile
                    },
                ),
            )
            withClue("the upkeep exile is a card a turn only because the enchantment lets us cast it") {
                LimitedCardRater.explain(theater).heuristicRating shouldBeGreaterThan
                    LimitedCardRater.explain(withoutGrant).heuristicRating
            }
        }

        test("the play-permission spelling of the pile grant reads the same: Evendo Brushrazer's exile is card draw") {
            // "Whenever you sacrifice a nontoken permanent, exile the top card of your library. During
            // your turn, as long as you've sacrificed a nontoken permanent this turn, you may play cards
            // exiled with this creature."
            withClue("the sacrifice trigger banks a card the creature lets us play") { tags("Evendo Brushrazer") shouldContain IntentTag.DRAW }
            val reading = AiReadingAudit.read(card("Evendo Brushrazer"))
            withClue("Evendo Brushrazer: $reading") { reading.readFully shouldBe true }
        }
    }
}

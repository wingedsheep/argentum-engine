package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * "Target opponent loses 3 life unless they sacrifice a nonland permanent of their choice or
 * discard a card" — the punisher on a chosen player, written either as an unless-clause they pay
 * ([com.wingedsheep.sdk.scripting.effects.PayOrSufferEffect], Starseer Mentor) or as a choice of
 * branches they make ([com.wingedsheep.sdk.scripting.effects.ChooseActionEffect], Thornplate
 * Intimidator). Every way out costs that player something, so the slot hurts them; and with a
 * card from hand among the ways out, it reads as the discard punisher Torment of Hailfire is.
 *
 * Unread, both slots read UNKNOWN and Thornplate Intimidator's trigger had no intent at all, though
 * Starseer Mentor's identical text already read as discard.
 */
class PunisherReadingAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    private fun trigger(card: String) =
        cardRegistry.requireCard(card).script.triggeredAbilities.first { it.targetRequirement != null }

    init {
        test("the punished player's slot reads as harmful") {
            for (card in listOf("Starseer Mentor", "Thornplate Intimidator")) {
                val ability = trigger(card)
                withClue("$card: every way out of the punisher is a loss for the opponent chosen") {
                    intents.effectTargetPolarities(ability.effect, listOf(ability.targetRequirement!!), card) shouldBe
                        listOf(TargetPolarity.HARMFUL)
                }
            }
        }

        test("a punisher whose suffer discards the payer's hand hurts the slot and reads as discard") {
            val tyrannize = cardRegistry.requireCard("Tyrannize")
            withClue("Tyrannize: target player discards their hand unless they pay 7 life — either way a loss") {
                com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer.forSpell(tyrannize) shouldBe listOf(TargetPolarity.HARMFUL)
                CardIntentAnalyzer.analyze(tyrannize).tags shouldContain IntentTag.DISCARD
                com.wingedsheep.ai.audit.AiReadingAudit.read(tyrannize).readFully shouldBe true
            }
        }

        test("an opponent's choice of losses that includes a discard reads as discard") {
            withClue("Thornplate Intimidator: sacrifice, discard or lose 3 life, the opponent's pick") {
                intents.forEffect(trigger("Thornplate Intimidator").effect).tags shouldContain IntentTag.DISCARD
            }
        }

        test("a life-loss toll an opponent may buy off with mana still reads as draining them") {
            withClue("Isolation Cell: the caster pays {2} or loses 2 life — either way it costs them") {
                intents.forCard(cardRegistry.requireCard("Isolation Cell")).tags shouldContain IntentTag.DAMAGE_TO_PLAYERS
            }
        }

        test("an opponent's mana tax on our payoff reads as that payoff") {
            withClue("Rhystic Study: the draw an opponent may tax away is still card draw") {
                CardIntentAnalyzer.analyze(cardRegistry.requireCard("Rhystic Study")).tags shouldContain IntentTag.DRAW
            }
            withClue("Kazuul, Tyrant of the Cliffs: the Ogre an attacker's controller may pay {3} to stop is a token maker") {
                CardIntentAnalyzer.analyze(cardRegistry.requireCard("Kazuul, Tyrant of the Cliffs")).tags shouldContain IntentTag.TOKEN_MAKER
            }
            withClue("Elesh Norn: a damage source's controller loses 2 life unless they pay {1} — a drain either way") {
                CardIntentAnalyzer.analyze(cardRegistry.requireCard("Elesh Norn")).tags shouldContain IntentTag.DAMAGE_TO_PLAYERS
            }
        }

        test("the target of an opponent-taxed payoff reads as the payoff does") {
            val ability = cardRegistry.requireCard("Scarwood Bandits").script.activatedAbilities.single()
            withClue("Scarwood Bandits: gaining control of the artifact, unless an opponent pays {2}, is aimed at theirs") {
                intents.effectTargetPolarities(ability.effect, ability.targetRequirements, "Scarwood Bandits") shouldBe
                    listOf(TargetPolarity.HARMFUL)
            }
        }
    }
}

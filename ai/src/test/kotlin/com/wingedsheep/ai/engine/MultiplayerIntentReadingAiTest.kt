package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe

class MultiplayerIntentReadingAiTest : ScenarioTestBase() {
    private fun card(name: String) = cardRegistry.getCard(name) ?: error("$name is not registered")
    private fun tags(name: String) = CardIntentAnalyzer.analyze(card(name)).tags

    init {
        test("a loss shield, a chosen-name discount and caster-assigned friend and foe groups") {
            tags("Stunning Reversal") shouldContain IntentTag.PROTECTION
            tags("Cheering Fanatic") shouldContain IntentTag.COST_REDUCER
            tags("Virtus's Maneuver") shouldContain IntentTag.REMOVAL
            tags("Virtus's Maneuver") shouldContain IntentTag.RECURSION
        }

        test("drawing in turn order benefits both players in a single target declaration") {
            TargetPolarityAnalyzer.forSpell(card("Huddle Up")) shouldBe listOf(TargetPolarity.BENEFICIAL)
        }

        test("a bite with two team creatures favors strong sources and an opposing victim") {
            TargetPolarityAnalyzer.forSpell(card("Combo Attack")) shouldBe
                listOf(TargetPolarity.BENEFICIAL, TargetPolarity.HARMFUL)
        }


        test("assist offers a conditional cost reduction on creatures and noncreature spells") {
            for (name in listOf("Charging Binox", "Gang Up")) {
                val spell = card(name)
                tags(name) shouldContain IntentTag.COST_REDUCER
                LimitedCardRater.heuristicRate(spell) shouldBeGreaterThan
                    LimitedCardRater.heuristicRate(spell.copy(keywords = spell.keywords - Keyword.ASSIST))
            }
        }

        test("returning stolen permanents to their owners is situational, and leaves every creature in play") {
            for (name in listOf("Homeward Path", "Brooding Saurian", "Order of Succession", "Assault Suit")) {
                withClue(name) {
                    tags(name) shouldContain IntentTag.CONTROL_TRANSFER
                    tags(name) shouldNotContain IntentTag.REMOVAL
                }
            }
            val reset = card("Homeward Path").script.activatedAbilities.single { !it.isManaAbility }.effect
            val gift = Effects.GiveControl(EffectTarget.Self, EffectTarget.PlayerRef(Player.ChosenOpponent))
            LimitedCardRater.effectValue(reset) shouldBeGreaterThan LimitedCardRater.effectValue(gift)
            LimitedCardRater.effectValue(reset) shouldBeLessThan LimitedCardRater.effectValue(Effects.Destroy(EffectTarget.ContextTarget(0)))
        }

        test("reversal affects every seat, and milling every player reaches opponents too") {
            tags("Aeon Engine") shouldBe setOf(IntentTag.SYMMETRIC_RULE)
            tags("Shared Trauma") shouldContain IntentTag.MILL
        }

        test("granted rules retain their purpose across groups, selections and emblems") {
            tags("Arcane Lighthouse") shouldContain IntentTag.COMBAT_ENHANCEMENT
            tags("Curse of Bounty") shouldContain IntentTag.COMBAT_ENHANCEMENT
            tags("Orzhov Advokist") shouldContain IntentTag.PROTECTION
            tags("War Cadence") shouldContain IntentTag.EVASION_GRANT
            tags("Teferi, Temporal Archmage") shouldContain IntentTag.OFF_TURN_PLAY
        }

        test("goad on opponents and an attack requirement on the source have opposite purposes") {
            tags("Disrupt Decorum") shouldContain IntentTag.FORCED_ATTACK
            tags("Parasitic Impetus") shouldContain IntentTag.FORCED_ATTACK
            tags("Agitator Ant") shouldContain IntentTag.FORCED_ATTACK
            tags("Ruhan of the Fomori") shouldContain IntentTag.COMBAT_RESTRICTION
            tags("Ruhan of the Fomori") shouldNotContain IntentTag.FORCED_ATTACK
        }

        test("an opposing creature that rewards its controller's opponents pays us on death") {
            val name = "Mathas, Fiend Seeker"
            tags(name) shouldContain IntentTag.DRAW
            tags(name) shouldContain IntentTag.LIFEGAIN
            val grant = card(name).script.triggeredAbilities.single().effect
            CardIntentAnalyzer.analyzeEffect(grant).tags shouldNotContain IntentTag.DRAW
        }

        test("a counter's payoff follows the ability that reads its bearers") {
            for ((name, tag) in mapOf("Kindred Boon" to IntentTag.PROTECTION, "Eye of Doom" to IntentTag.REMOVAL)) {
                val source = card(name)
                val trigger = source.script.triggeredAbilities.singleOrNull()
                val activation = source.script.activatedAbilities.single()
                val effect = trigger?.effect ?: activation.effect
                val targets = trigger?.allTargetRequirements ?: activation.targetRequirements
                withClue(name) { CardIntentAnalyzer.analyzeEffect(effect, targets, source = source).tags shouldContain tag }
            }
        }

        test("a nonmana alternative payment and affinity save mana, while cascade grants a free spell") {
            for (name in listOf("Marshland Bloodcaster", "Saheeli, the Gifted")) {
                withClue(name) {
                    tags(name) shouldContain IntentTag.COST_REDUCER
                    tags(name) shouldNotContain IntentTag.FREE_SPELL
                }
            }
            tags("Yidris, Maelstrom Wielder") shouldContain IntentTag.FREE_SPELL
            tags("Magus of the Mind") shouldContain IntentTag.FREE_SPELL
        }
    }
}

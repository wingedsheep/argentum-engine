package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.GrantStaticAbilityEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "At the beginning of combat on each opponent's turn, they may pay {2}. If they don't, creatures they
 * control can't attack Jaces you control this turn" (Jace, Multiverse Architect), "that opponent may pay
 * {X} … If they don't, they can't attack you this combat" (Champions of Minas Tirith): the attacker buys
 * their attack each turn or we are shielded from it. The paid branch is empty, so the gate used to read
 * as a tax with no intent, although the same grant outside a gate reads as protection, and rated nothing.
 */
class AttackTaxGrantReadingAiTest : ScenarioTestBase() {

    private fun attackTax(name: String): GatedEffect =
        cardRegistry.requireCard(name).script.triggeredAbilities
            .map { it.effect }.filterIsInstance<GatedEffect>().single()

    init {
        for (name in listOf("Jace, Multiverse Architect", "Champions of Minas Tirith")) {
            test("$name: an attack the active player must pay for reads as protection") {
                CardIntentAnalyzer.analyzeEffect(attackTax(name), emptyList()).tags shouldContain IntentTag.PROTECTION
                val reading = AiReadingAudit.read(cardRegistry.requireCard(name))
                withClue("$reading") { reading.readFully shouldBe true }
            }
        }

        test("the recurring attack tax adds to the rating, at a discount because it can be paid") {
            for (name in listOf("Jace, Multiverse Architect", "Champions of Minas Tirith")) {
                val tax = attackTax(name)
                val value = LimitedCardRater.effectValue(tax)
                withClue(name) {
                    value shouldBeGreaterThan 0.0
                    value shouldBeLessThan LimitedCardRater.effectValue(tax.otherwise!!)
                }
            }
            val champions = cardRegistry.requireCard("Champions of Minas Tirith")
            val withoutTax = champions.copy(
                script = champions.script.copy(triggeredAbilities = champions.script.triggeredAbilities.take(1))
            )
            LimitedCardRater.heuristicRate(champions) shouldBeGreaterThan LimitedCardRater.heuristicRate(withoutTax)
        }

        test("a creature that taxes attacks on us is worth more in play than its body, below a certain shield") {
            val champions = cardRegistry.requireCard("Champions of Minas Tirith")
            // Readings are cached by card name, so the body without the tax needs a name of its own.
            val withoutTax = champions.copy(
                name = "Untaxing Champions",
                script = champions.script.copy(triggeredAbilities = champions.script.triggeredAbilities.take(1))
            )
            val bonus = CardIntentAnalyzer.analyzeInPlay(champions).staticPriorValue -
                CardIntentAnalyzer.analyzeInPlay(withoutTax).staticPriorValue
            bonus shouldBe (0.6 plusOrMinus 1e-9)
        }

        test("a tax charged only as the creature enters is spent once it is in play") {
            val champions = cardRegistry.requireCard("Champions of Minas Tirith")
            val (enters, tax) = champions.script.triggeredAbilities
            fun withTriggers(name: String, vararg triggers: TriggeredAbility) = CardIntentAnalyzer.analyzeInPlay(
                champions.copy(name = name, script = champions.script.copy(triggeredAbilities = triggers.toList()))
            ).staticPriorValue

            val bare = withTriggers("Bare Champions", enters)
            withTriggers("Once-Taxing Champions", enters, enters.copy(effect = tax.effect)) shouldBe bare
            // The same tax as one part of a recurring trigger still counts.
            val composite = tax.copy(effect = CompositeEffect(listOf(enters.effect, tax.effect)))
            withTriggers("Composite Champions", enters, composite) shouldBeGreaterThan bare
        }

        test("a one-time tax another player can buy out of still rates as nothing") {
            val oneTime = attackTax("Champions of Minas Tirith").copy(
                decisionMaker = EffectTarget.PlayerRef(Player.TargetOpponent)
            )
            LimitedCardRater.effectValue(oneTime) shouldBe 0.0
        }

        test("a restriction that shields the paying player instead of us is not our protection") {
            val tax = attackTax("Jace, Multiverse Architect")
            val grant = tax.otherwise.shouldBeInstanceOf<GrantStaticAbilityEffect>()
            val shieldsThem = tax.copy(otherwise = grant.copy(target = EffectTarget.PlayerRef(Player.ActivePlayer)))

            CardIntentAnalyzer.analyzeEffect(shieldsThem, emptyList()).tags shouldBe emptySet()
            LimitedCardRater.effectValue(shieldsThem) shouldBe 0.0
        }
    }
}

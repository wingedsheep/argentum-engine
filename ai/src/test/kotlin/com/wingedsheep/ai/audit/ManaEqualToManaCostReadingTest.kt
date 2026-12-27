package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.AIPlayer
import com.wingedsheep.ai.engine.AiProfile
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/** "Add mana equal to enchanted permanent's mana cost" (Elemental Resonance), read and answered. */
class ManaEqualToManaCostReadingTest : FunSpec({

    test("an Aura that adds its host's mana cost is ramp for a permanent of our own") {
        val aura = card("Costly Echo") {
            manaCost = "{2}{G}{G}"
            typeLine = "Enchantment — Aura"
            auraTarget = TargetObject(filter = TargetFilter.Permanent)
            triggeredAbility {
                trigger = Triggers.you.beginningOf(Step.PRECOMBAT_MAIN)
                effect = Effects.AddManaEqualToManaCost(EffectTarget.EnchantedPermanent)
            }
        }
        AiReadingAudit.read(aura).readFully shouldBe true
        TargetPolarityAnalyzer.forSpell(aura) shouldBe listOf(TargetPolarity.BENEFICIAL)
        CardIntentAnalyzer.analyze(aura).tags shouldContain IntentTag.RAMP
    }

    val gold = card("Two-Tone Bear") { manaCost = "{W}{U}"; typeLine = "Creature — Bear"; power = 2; toughness = 2 }

    /** What the AI, playing [spell]s, picks for a hybrid [cost]. */
    fun answer(cost: String, spell: String = "Lava Axe"): String {
        val host = card("Hybrid Host") { manaCost = cost; typeLine = "Creature — Bear"; power = 1; toughness = 1 }
        val echo = card("Echo the Cost") {
            manaCost = "{0}"
            typeLine = "Instant"
            spell { effect = Effects.AddManaEqualToManaCost(target(TargetFilter.Permanent)) }
        }
        val cards = TestCards.all + host + echo + gold
        val driver = GameTestDriver().apply {
            registerCards(cards)
            initGame(Deck.of("Mountain" to 20, spell to 20), Deck.of("Plains" to 40), skipMulligans = true, startingPlayer = 0)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val me = driver.player1
        val permanent = driver.putCreatureOnBattlefield(me, host.name)
        driver.castSpell(me, driver.putCardInHand(me, echo.name), listOf(permanent))
        driver.bothPass()
        val decision = driver.state.pendingDecision.shouldBeInstanceOf<ChooseOptionDecision>()
        val ai = AIPlayer.create(CardRegistry().apply { register(cards) }, me, AiProfile.PRODUCTION_CHOICES)
        return decision.options[(ai.respondToDecision(driver.state, decision) as OptionChosenResponse).optionIndex]
    }

    test("a hybrid cost becomes the color our cards want, or the half with the most mana") {
        answer("{W/R}{W/R}") shouldBe "Add {R}{R}"
        answer("{2/R}") shouldBe "Add {C}{C}"
    }

    test("two colors our cards want alike come as one of each") {
        answer("{W/U}{W/U}", spell = gold.name) shouldBe "Add {W}{U}"
    }
})

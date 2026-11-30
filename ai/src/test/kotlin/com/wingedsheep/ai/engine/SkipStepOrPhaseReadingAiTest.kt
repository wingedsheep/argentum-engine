package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.chk.cards.ShisatoWhisperingHunter
import com.wingedsheep.mtg.sets.definitions.drk.cards.Fasting
import com.wingedsheep.mtg.sets.definitions.m12.cards.StonehornDignitary
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * [com.wingedsheep.sdk.scripting.effects.SkipStepOrPhaseEffect] — "target opponent skips their next
 * combat phase" (Stonehorn Dignitary), "that player skips their next untap step" (Shisato) — used to
 * be unread: no target polarity and no intent, so the AI couldn't tell a turn of the opponent's
 * attacks shut off from a body with an inert trigger. On an opponent it is harmful to them and reads
 * by the part it takes away; on its own controller (Fasting's skipped draw) it is a price.
 */
class SkipStepOrPhaseReadingAiTest : FunSpec({

    val cards = TestCards.all + listOf(StonehornDignitary, ShisatoWhisperingHunter, Fasting)
    val registry = CardRegistry().apply { register(cards) }

    test("an opponent's skipped combat phase is harmful to them and reads as a turn-long fog") {
        val trigger = StonehornDignitary.script.triggeredAbilities.single()
        TargetPolarityAnalyzer.forRequirements(trigger.effect, listOfNotNull(trigger.targetRequirement), source = StonehornDignitary) shouldBe listOf(TargetPolarity.HARMFUL)
        CardIntentAnalyzer.analyze(StonehornDignitary).tags shouldContain IntentTag.PROTECTION
    }

    test("an opponent's skipped untap step reads as a tapper's lock") {
        CardIntentAnalyzer.analyze(ShisatoWhisperingHunter).tags shouldContain IntentTag.TAPPER
    }

    test("Stonehorn Dignitary, Shisato and Fasting read fully") {
        for (card in listOf(StonehornDignitary, ShisatoWhisperingHunter, Fasting)) {
            val reading = AiReadingAudit.read(card)
            withClue("${card.name}: $reading") { reading.readFully shouldBe true }
        }
    }

    test("the AI casts Stonehorn Dignitary in its main phase") {
        val d = GameTestDriver().apply {
            registerCards(cards)
            initMirrorMatch(deck = Deck.of("Plains" to 40), skipMulligans = true, startingPlayer = 0)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        repeat(4) { d.putLandOnBattlefield(d.player1, "Plains") }
        val dignitary = d.putCardInHand(d.player1, "Stonehorn Dignitary")
        val chosen = AIPlayer.create(registry, d.player1, AiProfile.LIVE)
            .chooseFrom(d.state, d.legalActions(d.player1)).action
        chosen.shouldBeInstanceOf<CastSpell>().cardId shouldBe dignitary
    }
})

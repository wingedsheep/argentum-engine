package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Obsidian Fireheart's "put a blaze counter on target land … it has 'at the beginning of your
 * upkeep, this land deals 1 damage to you'": the counter marks the curse and the granted trigger
 * burns the land's own controller, so the target is an opponent's land and the ability is a
 * recurring clock on that player.
 */
class BlazeCounterReadingTest : FunSpec({

    test("a blaze counter and a self-burning granted trigger aim at an opponent's land as damage") {
        val fireheart = MtgSetCatalog.all.flatMap { it.cards }.first { it.name == "Obsidian Fireheart" }
        AiReadingAudit.read(fireheart).readFully shouldBe true
        val ability = fireheart.script.activatedAbilities.single()
        TargetPolarityAnalyzer.forAbility(fireheart, ability) shouldBe listOf(TargetPolarity.HARMFUL)
        CardIntentAnalyzer.analyze(fireheart).tags shouldContain IntentTag.DAMAGE_TO_PLAYERS
    }
})

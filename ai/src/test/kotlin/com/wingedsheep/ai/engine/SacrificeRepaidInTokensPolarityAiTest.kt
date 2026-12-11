package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.definitions.mor.cards.WarrenWeirding
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * "Target player sacrifices a creature. If a Goblin is sacrificed this way, that player creates two
 * 1/1 Goblin Rogue tokens" (Warren Weirding): an edict on the opponent, or a Goblin of ours turned
 * into two hasty ones, so the player slot stays open for the simulation instead of reading as two
 * disagreeing steps.
 */
class SacrificeRepaidInTokensPolarityAiTest : FunSpec({

    test("a sacrifice repaid in tokens to the same player reads flexible") {
        TargetPolarityAnalyzer.forSpell(WarrenWeirding) shouldBe listOf(TargetPolarity.FLEXIBLE)
    }

    test("Warren Weirding reads fully") {
        val reading = AiReadingAudit.read(WarrenWeirding)
        withClue("$reading") { reading.readFully shouldBe true }
    }
})

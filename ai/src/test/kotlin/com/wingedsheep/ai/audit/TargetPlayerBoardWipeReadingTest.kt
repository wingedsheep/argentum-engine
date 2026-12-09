package com.wingedsheep.ai.audit

import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Ajani Vengeant's −7, "destroy all lands target player controls": the destroy matches the whole
 * battlefield, but its filter's controller confines it to the target player's board, so the player
 * slot is one to aim at an opponent. Unread, the slot was "can't tell if this helps or hurts".
 */
class TargetPlayerBoardWipeReadingTest : FunSpec({

    test("a destroy-all confined to target player's permanents aims the player slot at an opponent") {
        val ajani = MtgSetCatalog.all.flatMap { it.cards }.first { it.name == "Ajani Vengeant" }
        AiReadingAudit.read(ajani).readFully shouldBe true
        val ultimate = ajani.script.activatedAbilities.last()
        TargetPolarityAnalyzer.forAbility(ajani, ultimate) shouldBe listOf(TargetPolarity.HARMFUL)
    }
})

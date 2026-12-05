package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * An evasion static handed out by an effect — Surge Engine's `{U}: This creature loses defender and
 * gains "This creature can't be blocked."`, a [com.wingedsheep.sdk.scripting.effects.GrantStaticAbilityEffect]
 * carrying `CantBeBlocked` — reads as the printed static does, [IntentTag.EVASION_GRANT]. The quoted
 * grant is an ability (losing all abilities takes it), so it is no longer spelled as the
 * `GrantKeyword(CANT_BE_BLOCKED)` rules effect the evasion reader already knew.
 */
class GrantedEvasionStaticReadingAiTest : ScenarioTestBase() {

    init {
        test("Surge Engine's granted \"can't be blocked\" reads as an evasion grant") {
            val engine = cardRegistry.requireCard("Surge Engine")
            val ability = engine.script.activatedAbilities[0]
            CardIntentAnalyzer.analyzeEffect(ability.effect, ability.targetRequirements, source = engine).tags shouldContain
                IntentTag.EVASION_GRANT
            val reading = AiReadingAudit.read(engine)
            withClue("$reading") { reading.readFully shouldBe true }
        }
    }
}

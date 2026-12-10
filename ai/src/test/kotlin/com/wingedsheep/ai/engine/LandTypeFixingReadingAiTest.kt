package com.wingedsheep.ai.engine

import com.wingedsheep.ai.audit.AiReadingAudit
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Land-type fixing and the land utility around it:
 *
 * - "Lands you control are every basic land type in addition to their other types" (Prismatic
 *   Omen, a `GrantAdditionalTypesToGroup` over our lands) gives each land every basic type's mana
 *   ability — colour fixing, read as [IntentTag.RAMP] as Realmwright's chosen type is. Urborg's
 *   "each land is a Swamp" reaches every player's lands and earns no tag.
 * - "{R}, {T}: Shuffle your library" (Madblind Mountain) only shuffles its controller's own
 *   library: no target, nothing to answer, so the ability needs no intent.
 *
 * Unread, Prismatic Omen's static was "abilities not recognised" and Madblind Mountain's ability
 * had no intent.
 */
class LandTypeFixingReadingAiTest : ScenarioTestBase() {
    init {
        test("adding every basic land type to our lands reads as mana fixing") {
            CardIntentAnalyzer.analyze(cardRegistry.requireCard("Prismatic Omen")).tags shouldContain IntentTag.RAMP
            withClue("Urborg fixes every player's lands, not only ours") {
                CardIntentAnalyzer.analyze(cardRegistry.requireCard("Urborg, Tomb of Yawgmoth")).tags shouldNotContain IntentTag.RAMP
            }
        }

        test("shuffling our own library needs no intent") {
            AiReadingAudit.read(cardRegistry.requireCard("Madblind Mountain")).readFully shouldBe true
        }
    }
}

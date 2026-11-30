package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * A group attack requirement over the creatures a *target player* controls — Gideon Jura's "+2:
 * During target opponent's next turn, creatures that player controls attack Gideon Jura if able" —
 * takes that player's attack choice away, so the player slot reads [TargetPolarity.HARMFUL]: the
 * group mirror of the per-creature forced attack (Alluring Siren).
 *
 * Unread, the slot was an unknown in the reading audit: the effect names the player only through
 * its group filter, never as its own target.
 */
class MustAttackGroupTargetPlayerReadingAiTest : ScenarioTestBase() {

    private val intents by lazy { IntentCatalog.of(cardRegistry) }

    init {
        test("forcing a target opponent's creatures to attack reads harmful to that opponent") {
            val plusTwo = cardRegistry.getCard("Gideon Jura")!!.activatedAbilities.first()
            withClue("Gideon Jura +2: the targeted opponent's creatures must attack Gideon") {
                intents.abilityTargetPolarities("Gideon Jura", plusTwo.id) shouldBe listOf(TargetPolarity.HARMFUL)
            }
        }
    }
}

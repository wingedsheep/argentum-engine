package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.UntapLimitPerStep
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.assertions.withClue

/**
 * A symmetric cap on how many permanents each player untaps — Stoic Angel's "players can't untap
 * more than one creature during their untap steps". Unread, its static was "abilities not
 * recognised" and the Angel read as a vanilla flier.
 */
class UntapLockReadingAiTest : ScenarioTestBase() {

    private fun card(name: String) = cardRegistry.getCard(name)!!

    init {
        test("a symmetric untap cap reads as an untap lock") {
            CardIntentAnalyzer.analyze(card("Stoic Angel")).tags shouldContain IntentTag.UNTAP_LOCK
        }

        test("an opponents-only cap stays a tapper, and one on its controller alone is a price") {
            val opponents = CardIntentAnalyzer.staticTags(
                UntapLimitPerStep(GameObjectFilter.Creature, 1, Player.EachOpponent)
            )
            opponents shouldContain IntentTag.TAPPER
            opponents shouldNotContain IntentTag.UNTAP_LOCK
            CardIntentAnalyzer.staticTags(UntapLimitPerStep(GameObjectFilter.Creature, 1, Player.You)) shouldNotContain
                IntentTag.UNTAP_LOCK
        }

        test("the draft heuristic gives the lock a static term") {
            val terms = LimitedCardRater.explain(card("Stoic Angel")).heuristic
            withClue("terms: $terms") {
                terms.filter { it.part.startsWith("Static") }.sumOf { it.value } shouldBeGreaterThan 0.0
            }
        }
    }
}

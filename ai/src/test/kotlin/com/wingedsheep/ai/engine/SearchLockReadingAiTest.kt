package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.PlayersCantSearchLibraries
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * [IntentTag.SEARCH_LOCK] — a `PlayersCantSearchLibraries` static over every player or the
 * opponents: Leonin Arbiter's "Players can't search libraries" (opt-out and all), Ashiok, Dream
 * Render's own-library ban. Unread, the Arbiter was "abilities not recognised".
 */
class SearchLockReadingAiTest : ScenarioTestBase() {

    init {
        test("a symmetric or opponents-only search ban reads as a search lock") {
            listOf("Leonin Arbiter", "Ashiok, Dream Render").forEach { name ->
                withClue(name) {
                    CardIntentAnalyzer.analyze(cardRegistry.getCard(name)!!).tags shouldContain IntentTag.SEARCH_LOCK
                }
            }
        }

        test("a ban on its own controller alone is a price, not a lock") {
            val selfBan = card("Self Search Ban") {
                typeLine = "Enchantment"
                staticAbility { ability = PlayersCantSearchLibraries(Player.You) }
            }
            CardIntentAnalyzer.analyze(selfBan).tags shouldNotContain IntentTag.SEARCH_LOCK
        }
    }
}

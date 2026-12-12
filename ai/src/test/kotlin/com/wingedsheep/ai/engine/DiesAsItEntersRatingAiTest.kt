package com.wingedsheep.ai.engine

import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.doubles.shouldBeLessThan

/**
 * Force of Savagery is an 8/0 for three: on stats per mana alone it outrated real creatures, yet it
 * dies as it enters. A printed 0 toughness the card itself makes up for is still a real body.
 */
class DiesAsItEntersRatingAiTest : ScenarioTestBase() {
    private fun rate(name: String) = LimitedCardRater.heuristicRate(cardRegistry.getCard(name)!!)

    init {
        test("an 8/0 with nothing to keep it alive rates below a vanilla 2/2") {
            rate("Force of Savagery") shouldBeLessThan rate("Grizzly Bears")
        }

        test("a 0/0 that enters with its own counters keeps a creature's rating") {
            rate("Clockwork Beetle") shouldBeGreaterThan rate("Force of Savagery")
        }
    }
}

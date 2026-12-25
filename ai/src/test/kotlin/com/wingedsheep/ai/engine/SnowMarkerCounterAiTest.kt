package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Rimefeather Owl's ice counter makes its bearer snow, which only matters because the Owl counts snow
 * permanents: either side's permanent will do, so long as it isn't snow yet. Thrumming Stone's granted
 * ripple casts more spells for free, as granted cascade does.
 */
class SnowMarkerCounterAiTest : ScenarioTestBase() {

    init {
        test("a counter that makes its bearer snow can go on either side") {
            TargetPolarityAnalyzer.counterCarrierPolarity(cardRegistry.getCard("Rimefeather Owl")!!, CounterType.ICE) shouldBe
                TargetPolarity.FLEXIBLE
        }

        test("the Owl marks a permanent that isn't snow yet") {
            val game = scenario()
                .withPlayers()
                .withTurnNumber(10)
                .withActivePlayer(1)
                .withCardOnBattlefield(1, "Rimefeather Owl")
                .withLandsOnBattlefield(1, "Snow-Covered Island", 2)
                .withCardOnBattlefield(2, "Hill Giant")
                .build()
                .advanceToPriority(1, Step.PRECOMBAT_MAIN)
            val action = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE).chooseAction(game.state) as? ActivateAbility
            action?.targets shouldBe listOf(ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!))
        }

        test("snow permanents not untapping reads as a lock on both sides") {
            IntentCatalog.of(cardRegistry).forName("Freyalise's Radiance")!!.tags shouldContain IntentTag.UNTAP_LOCK
        }

        test("granted ripple casts spells for free") {
            IntentCatalog.of(cardRegistry).forName("Thrumming Stone")!!.tags shouldContain IntentTag.FREE_SPELL
        }
    }
}

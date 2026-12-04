package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.mtg.sets.definitions.dis.cards.Condemn
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * "Its controller gains life equal to its toughness" (Condemn): the life goes to the controller of
 * the creature the card answers — the opponent — so it is removal, not a lifegain card, and feeds
 * none of our lifegain payoffs.
 */
class OpponentLifeCompensationAiTest : FunSpec({
    test("life gained by the answered creature's controller is not our lifegain") {
        val tags = CardIntentAnalyzer.analyze(Condemn).tags
        tags shouldContain IntentTag.REMOVAL
        tags shouldNotContain IntentTag.LIFEGAIN
        SynergyAxes.of(Condemn).feeds shouldNotContain SynergyAxis.LIFEGAIN
    }
})

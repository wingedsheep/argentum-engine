package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.GraveyardSynergy
import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.mtg.sets.MtgSetCatalog
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * "When this Aura is put into a graveyard from the battlefield, return it to its owner's hand"
 * (Glistening Oil): a card that only brings itself back uses no other card in the graveyard, so a
 * stocked graveyard is worth nothing to it. A card with an ability it can use from the graveyard
 * still rewards filling one, whatever that ability returns.
 */
class SelfReturnGraveyardReadingAiTest : FunSpec({

    fun card(name: String) = MtgSetCatalog.all.flatMap { it.cards }.first { it.name == name }

    test("a permanent that only returns itself when it dies is no graveyard payoff") {
        val oil = card("Glistening Oil")
        GraveyardSynergy.isPayoff(oil) shouldBe false
        SynergyAxes.of(oil).rewards shouldNotContain SynergyAxis.GRAVEYARD
    }

    test("abilities used from the graveyard are still payoffs") {
        for (name in listOf("Reassembling Skeleton", "Bloodghast", "Erebos's Titan")) {
            withClue(name) {
                GraveyardSynergy.isPayoff(card(name)) shouldBe true
                SynergyAxes.of(card(name)).rewards shouldContain SynergyAxis.GRAVEYARD
            }
        }
    }
})

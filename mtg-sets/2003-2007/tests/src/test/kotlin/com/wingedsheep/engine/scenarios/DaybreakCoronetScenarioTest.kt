package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Daybreak Coronet — "Enchant creature with another Aura attached to it". The restriction counts
 * only Auras other than the Coronet itself: it can't be cast on an unenchanted creature, and once
 * the other Aura leaves, the enchant state-based action puts the Coronet into the graveyard even
 * though the Coronet is still attached.
 */
class DaybreakCoronetScenarioTest : ScenarioTestBase() {
    init {
        test("can't enchant a creature with no other Aura attached") {
            val g = scenario().withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Daybreak Coronet")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withActivePlayer(1).build()

            g.castSpell(1, "Daybreak Coronet", g.findPermanent("Grizzly Bears")!!).error.shouldNotBeNull()
            g.state.stack.size shouldBe 0
        }

        test("enchants a creature with another Aura and grants +3/+3, first strike, vigilance, lifelink") {
            val g = scenario().withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Holy Strength", "Grizzly Bears")
                .withCardInHand(1, "Daybreak Coronet")
                .withLandsOnBattlefield(1, "Plains", 2)
                .withActivePlayer(1).build()
            val bears = g.findPermanent("Grizzly Bears")!!

            g.castSpell(1, "Daybreak Coronet", bears).error shouldBe null
            g.resolveStack()

            val coronet = g.findPermanent("Daybreak Coronet")!!
            g.state.getEntity(coronet)!!.get<AttachedToComponent>()!!.targetId shouldBe bears
            // 2/2 + Holy Strength (+1/+2) + Coronet (+3/+3)
            g.state.projectedState.getPower(bears) shouldBe 6
            g.state.projectedState.getToughness(bears) shouldBe 7
            g.state.projectedState.hasKeyword(bears, Keyword.FIRST_STRIKE) shouldBe true
            g.state.projectedState.hasKeyword(bears, Keyword.VIGILANCE) shouldBe true
            g.state.projectedState.hasKeyword(bears, Keyword.LIFELINK) shouldBe true
        }

        test("goes to the graveyard when the other Aura stops enchanting the creature") {
            val g = scenario().withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardAttachedTo(1, "Holy Strength", "Grizzly Bears")
                .withCardInHand(1, "Daybreak Coronet")
                .withCardInHand(1, "Disenchant")
                .withLandsOnBattlefield(1, "Plains", 4)
                .withActivePlayer(1).build()
            val bears = g.findPermanent("Grizzly Bears")!!

            g.castSpell(1, "Daybreak Coronet", bears).error shouldBe null
            g.resolveStack()
            g.isOnBattlefield("Daybreak Coronet") shouldBe true

            g.castSpell(1, "Disenchant", g.findPermanent("Holy Strength")!!).error shouldBe null
            g.resolveStack()

            g.isInGraveyard(1, "Holy Strength") shouldBe true
            g.isInGraveyard(1, "Daybreak Coronet") shouldBe true
            g.state.projectedState.getPower(bears) shouldBe 2
            g.state.projectedState.hasKeyword(bears, Keyword.LIFELINK) shouldBe false
        }
    }
}

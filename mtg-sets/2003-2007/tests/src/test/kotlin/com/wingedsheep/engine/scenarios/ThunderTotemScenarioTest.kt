package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.ThunderTotem
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Thunder Totem (TSP #265) — "{T}: Add {W}. {1}{W}{W}: This artifact becomes a 2/2 white Spirit
 * artifact creature with flying and first strike until end of turn."
 */
class ThunderTotemScenarioTest : FunSpec({

    val animate = ThunderTotem.activatedAbilities[1].id

    test("{1}{W}{W} makes it a 2/2 white Spirit artifact creature with flying and first strike until end of turn") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(ThunderTotem))
        d.initMirrorMatch(deck = Deck.of("Plains" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val totem = d.putPermanentOnBattlefield(d.player1, "Thunder Totem")
        d.state.projectedState.isCreature(totem) shouldBe false

        d.giveColorlessMana(d.player1, 1)
        d.giveMana(d.player1, Color.WHITE, 2)
        d.submitSuccess(ActivateAbility(d.player1, totem, animate))
        d.bothPass()

        val animated = d.state.projectedState
        animated.isCreature(totem) shouldBe true
        animated.hasType(totem, "ARTIFACT") shouldBe true
        animated.hasSubtype(totem, "Spirit") shouldBe true
        animated.hasColor(totem, Color.WHITE) shouldBe true
        animated.getPower(totem) shouldBe 2
        animated.getToughness(totem) shouldBe 2
        animated.hasKeyword(totem, Keyword.FLYING) shouldBe true
        animated.hasKeyword(totem, Keyword.FIRST_STRIKE) shouldBe true

        d.passPriorityUntil(Step.UPKEEP, d.player2)
        val reverted = d.state.projectedState
        reverted.isCreature(totem) shouldBe false
        reverted.hasType(totem, "ARTIFACT") shouldBe true
        reverted.hasSubtype(totem, "Spirit") shouldBe false
        reverted.hasColor(totem, Color.WHITE) shouldBe false
        reverted.hasKeyword(totem, Keyword.FLYING) shouldBe false
        reverted.hasKeyword(totem, Keyword.FIRST_STRIKE) shouldBe false
    }
})

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.shm.cards.PaintersServant
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Painter's Servant (SHM #257) — "As this creature enters, choose a color. All cards that aren't on
 * the battlefield, spells, and permanents are the chosen color in addition to their other colors."
 *
 * The engine half is `GrantChosenColorOffBattlefieldTest`; this pins the card's wiring through a
 * real cast: the color prompt as it enters, then every permanent (itself included), every card off
 * the battlefield of either player, and colors it adds rather than replaces.
 */
class PaintersServantScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(PaintersServant))
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    test("the chosen color is added to permanents, cards in hand and graveyards, of both players") {
        val d = driver()
        d.putLandOnBattlefield(d.player1, "Mountain")
        d.putLandOnBattlefield(d.player1, "Mountain")
        val courser = d.putCreatureOnBattlefield(d.player2, "Centaur Courser")
        val boltInHand = d.putCardInHand(d.player2, "Lightning Bolt")
        val boltInYard = d.putCardInGraveyard(d.player1, "Lightning Bolt")
        val servant = d.putCardInHand(d.player1, "Painter's Servant")

        d.castSpell(d.player1, servant).error shouldBe null
        d.bothPass()
        val decision = d.pendingDecision
        decision.shouldBeInstanceOf<ChooseColorDecision>()
        d.submitDecision(d.player1, ColorChosenResponse(decision.id, Color.BLUE)).error shouldBe null

        val projected = d.state.projectedState
        projected.getColors(servant) shouldBe setOf("BLUE")
        projected.getColors(courser) shouldBe setOf("GREEN", "BLUE")
        projected.colorsOf(boltInHand) shouldBe setOf("RED", "BLUE")
        projected.colorsOf(boltInYard) shouldBe setOf("RED", "BLUE")
    }

    test("before it enters, nothing is painted") {
        val d = driver()
        val bolt = d.putCardInHand(d.player2, "Lightning Bolt")
        d.state.projectedState.colorsOf(bolt) shouldBe setOf("RED")
    }
})

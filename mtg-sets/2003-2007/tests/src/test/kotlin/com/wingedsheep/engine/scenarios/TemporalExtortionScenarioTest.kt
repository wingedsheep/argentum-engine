package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.player.ExtraTurnsComponent
import com.wingedsheep.engine.state.components.player.SkipNextTurnComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.TemporalExtortion
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Temporal Extortion — "When you cast this spell, any player may pay half their life, rounded up.
 * If a player does, counter Temporal Extortion. Take an extra turn after this one."
 *
 * Pins that "half their life" is read off the player being asked (not the caster) and rounded up,
 * that the active player is asked first (2007-02-01), and that the extra turn happens only when
 * every player declines.
 */
class TemporalExtortionScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(TemporalExtortion))
        initMirrorMatch(Deck.of("Swamp" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** Player 1 (active) casts Temporal Extortion and the cast trigger resolves. */
    fun GameTestDriver.castExtortion() {
        val extortion = putCardInHand(player1, "Temporal Extortion")
        giveMana(player1, Color.BLACK, 4)
        castSpell(player1, extortion).error shouldBe null
        bothPass().error shouldBe null // resolve the cast trigger
    }

    test("an opponent at 7 life pays 4 (half, rounded up) to counter it; no extra turn") {
        val d = driver()
        d.setLifeTotal(d.player2, 7)
        d.castExtortion()

        withClue("the active player (the caster) is asked first") {
            d.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe d.player1
        }
        d.submitYesNo(d.player1, false).error shouldBe null
        d.getLifeTotal(d.player1) shouldBe 20

        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>().playerId shouldBe d.player2
        d.submitYesNo(d.player2, true).error shouldBe null
        withClue("half of the payer's own 7 life, rounded up, is 4") {
            d.getLifeTotal(d.player2) shouldBe 3
        }
        d.getLifeTotal(d.player1) shouldBe 20

        withClue("Temporal Extortion was countered") {
            d.getGraveyardCardNames(d.player1) shouldContain "Temporal Extortion"
        }
        d.state.getEntity(d.player1)?.get<ExtraTurnsComponent>()?.pending.orEmpty().size shouldBe 0
        d.state.getEntity(d.player2)?.has<SkipNextTurnComponent>() shouldBe false
    }

    test("if every player declines, the caster takes an extra turn") {
        val d = driver()
        d.castExtortion()

        d.submitYesNo(d.player1, false).error shouldBe null
        d.submitYesNo(d.player2, false).error shouldBe null
        d.pendingDecision shouldBe null
        d.getLifeTotal(d.player1) shouldBe 20
        d.getLifeTotal(d.player2) shouldBe 20

        d.bothPass().error shouldBe null // resolve Temporal Extortion
        d.getGraveyardCardNames(d.player1) shouldContain "Temporal Extortion"
        withClue("player 1 has an extra turn queued, so player 2 skips their next turn") {
            d.state.getEntity(d.player1)?.get<ExtraTurnsComponent>()?.pending?.size shouldBe 1
            d.state.getEntity(d.player2)?.has<SkipNextTurnComponent>() shouldBe true
        }
    }
})

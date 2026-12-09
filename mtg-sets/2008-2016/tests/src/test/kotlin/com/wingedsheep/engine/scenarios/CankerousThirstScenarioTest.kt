package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.eve.cards.CankerousThirst
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Cankerous Thirst (EVE #116) — {3}{B/G} Instant.
 *
 *   If {B} was spent to cast this spell, you may have target creature get -3/-3 until end of turn.
 *   If {G} was spent to cast this spell, you may have target creature get +3/+3 until end of turn.
 *   (Do both if {B}{G} was spent.)
 *
 * Both targets are chosen on cast whatever mana is spent; each half only offers its "you may" when its
 * colour was spent, and the two targets may be the same creature.
 */
class CankerousThirstScenarioTest : FunSpec({

    class Board(val d: GameTestDriver, val mine: EntityId, val theirs: EntityId, val thirst: EntityId)

    fun setup(): Board {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + listOf(CankerousThirst))
            initMirrorMatch(Deck.of("Forest" to 40), startingPlayer = 0)
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val mine = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val theirs = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val thirst = d.putCardInHand(d.player1, "Cankerous Thirst")
        return Board(d, mine, theirs, thirst)
    }

    fun Board.cast(black: Int, green: Int, shrink: EntityId, pump: EntityId) {
        if (black > 0) d.giveMana(d.player1, Color.BLACK, black)
        if (green > 0) d.giveMana(d.player1, Color.GREEN, green)
        d.castSpell(d.player1, thirst, listOf(shrink, pump)).error shouldBe null
        d.bothPass().error shouldBe null
    }

    fun Board.answer(choice: Boolean) {
        d.pendingDecision.shouldBeInstanceOf<YesNoDecision>()
        d.submitYesNo(d.player1, choice).error shouldBe null
    }

    test("{B} only — offers just the -3/-3, which kills the opposing Bears; the +3/+3 target is untouched") {
        val b = setup()
        b.cast(black = 4, green = 0, shrink = b.theirs, pump = b.mine)
        b.answer(true)
        b.d.pendingDecision shouldBe null
        b.d.getGraveyardCardNames(b.d.player2).contains("Grizzly Bears") shouldBe true
        b.d.state.projectedState.getPower(b.mine) shouldBe 2
    }

    test("{G} only — offers just the +3/+3; the -3/-3 target is untouched") {
        val b = setup()
        b.cast(black = 0, green = 4, shrink = b.theirs, pump = b.mine)
        b.answer(true)
        b.d.pendingDecision shouldBe null
        b.d.state.projectedState.getPower(b.mine) shouldBe 5
        b.d.state.projectedState.getToughness(b.mine) shouldBe 5
        b.d.state.projectedState.getPower(b.theirs) shouldBe 2
    }

    test("{B}{G} with the same creature as both targets — -3/-3 then +3/+3 leaves it alive") {
        val b = setup()
        b.cast(black = 1, green = 3, shrink = b.mine, pump = b.mine)
        b.answer(true)
        b.answer(true)
        b.d.pendingDecision shouldBe null
        b.d.state.projectedState.getPower(b.mine) shouldBe 2
        b.d.state.projectedState.getToughness(b.mine) shouldBe 2
        b.d.getGraveyardCardNames(b.d.player1).contains("Grizzly Bears") shouldBe false
    }

    test("{B}{G} — each half is optional: declining the -3/-3 still offers the +3/+3") {
        val b = setup()
        b.cast(black = 1, green = 3, shrink = b.theirs, pump = b.mine)
        b.answer(false)
        b.answer(true)
        b.d.state.projectedState.getPower(b.theirs) shouldBe 2
        b.d.state.projectedState.getPower(b.mine) shouldBe 5
    }
})

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.sok.cards.Twincast
import com.wingedsheep.mtg.sets.definitions.tsp.cards.MightOfOldKrosa
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Might of Old Krosa (TSP #204): "Target creature gets +2/+2 until end of turn. If you cast this
 * spell during your main phase, that creature gets +4/+4 until end of turn instead."
 */
class MightOfOldKrosaScenarioTest : FunSpec({

    fun driver(startingPlayer: Int = 0): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(MightOfOldKrosa, Twincast))
        d.initMirrorMatch(deck = Deck.of("Forest" to 40), startingPlayer = startingPlayer)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.castMight(target: EntityId): EntityId {
        val might = putCardInHand(player1, "Might of Old Krosa")
        giveMana(player1, Color.GREEN, 1)
        castSpell(player1, might, listOf(target)).error shouldBe null
        return might
    }

    fun GameTestDriver.shouldHaveSize(creature: EntityId, size: Int) {
        state.projectedState.getPower(creature) shouldBe size
        state.projectedState.getToughness(creature) shouldBe size
    }

    test("cast during your main phase: +4/+4 instead of +2/+2, until end of turn") {
        val d = driver()
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.castMight(bears)
        d.bothPass()
        d.shouldHaveSize(bears, 6)

        d.passPriorityUntil(Step.UPKEEP)
        d.shouldHaveSize(bears, 2)
    }

    test("cast on your turn outside a main phase: +2/+2") {
        val d = driver()
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.passPriorityUntil(Step.END)
        d.castMight(bears)
        d.bothPass()
        d.shouldHaveSize(bears, 4)
    }

    test("cast during the opponent's main phase: +2/+2") {
        val d = driver(startingPlayer = 1)
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.passPriority(d.player2)
        d.castMight(bears)
        d.bothPass()
        d.shouldHaveSize(bears, 4)
    }

    test("a copy made during your main phase was not cast, so it gives only +2/+2") {
        val d = driver()
        val original = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val copied = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val might = d.castMight(original)
        val twincast = d.putCardInHand(d.player1, "Twincast")
        d.giveMana(d.player1, Color.BLUE, 2)
        d.castSpellWithTargets(d.player1, twincast, listOf(ChosenTarget.Spell(might))).error shouldBe null
        d.bothPass()
        d.pendingDecision.shouldBeInstanceOf<ChooseTargetsDecision>()
        d.submitTargetSelection(d.player1, listOf(copied)).error shouldBe null

        withClue("the copy resolves first") {
            d.bothPass()
            d.stackSize shouldBe 1
            d.shouldHaveSize(copied, 4)
            d.shouldHaveSize(original, 2)
        }
        withClue("the original was cast in the main phase") {
            d.bothPass()
            d.shouldHaveSize(original, 6)
            d.shouldHaveSize(copied, 4)
        }
    }
})

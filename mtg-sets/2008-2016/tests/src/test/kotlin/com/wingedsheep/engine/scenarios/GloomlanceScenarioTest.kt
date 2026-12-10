package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.shm.cards.Gloomlance
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Gloomlance (SHM #67) — "Destroy target creature. If that creature was green or white, its
 * controller discards a card."
 *
 * The colour is read off the creature before it is destroyed (it is gone by the time the rider
 * checks), and the discard belongs to the creature's controller, who chooses it.
 */
class GloomlanceScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(Gloomlance))
        d.initMirrorMatch(deck = Deck.of("Swamp" to 40), startingLife = 20)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        repeat(5) { d.putLandOnBattlefield(d.activePlayer!!, "Swamp") }
        return d
    }

    fun GameTestDriver.lance(creature: EntityId) {
        val caster = activePlayer!!
        castSpellWithTargets(caster, putCardInHand(caster, "Gloomlance"), listOf(ChosenTarget.Permanent(creature)))
        bothPass()
    }

    test("destroying a white creature makes its controller discard a card of their choice") {
        val d = driver()
        val opponent = d.getOpponent(d.activePlayer!!)
        val lions = d.putCreatureOnBattlefield(opponent, "Savannah Lions")
        val toss = d.putCardInHand(opponent, "Forest")
        d.putCardInHand(opponent, "Swamp")
        val handBefore = d.getHandSize(opponent)

        d.lance(lions)

        val select = d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        withClue("the destroyed creature's controller chooses") { select.playerId shouldBe opponent }
        d.submitCardSelection(opponent, listOf(toss))

        d.getGraveyard(opponent) shouldContain lions
        d.getGraveyard(opponent) shouldContain toss
        d.getHandSize(opponent) shouldBe handBefore - 1
    }

    test("destroying a green creature also triggers the discard") {
        val d = driver()
        val opponent = d.getOpponent(d.activePlayer!!)
        val bears = d.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        val toss = d.putCardInHand(opponent, "Forest")

        d.lance(bears)

        d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().playerId shouldBe opponent
        d.submitCardSelection(opponent, listOf(toss))
        d.getGraveyard(opponent) shouldContain toss
    }

    test("destroying a creature that is neither green nor white causes no discard") {
        val d = driver()
        val opponent = d.getOpponent(d.activePlayer!!)
        val goblin = d.putCreatureOnBattlefield(opponent, "Test Goblin Scout")
        d.putCardInHand(opponent, "Forest")
        val handBefore = d.getHandSize(opponent)

        d.lance(goblin)

        d.pendingDecision shouldBe null
        d.getGraveyard(opponent) shouldContain goblin
        d.getHandSize(opponent) shouldBe handBefore
        d.state.stack.isEmpty() shouldBe true
    }
})

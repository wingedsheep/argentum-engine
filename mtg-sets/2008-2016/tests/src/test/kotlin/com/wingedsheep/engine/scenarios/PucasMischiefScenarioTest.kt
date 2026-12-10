package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.shm.cards.PucasMischief
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Puca's Mischief (SHM #47) — "At the beginning of your upkeep, you may exchange control of target
 * nonland permanent you control and target nonland permanent an opponent controls with equal or
 * lesser mana value."
 *
 * The second target's filter reads the first target's mana value (`manaValueAtMostEntity` against a
 * sibling target), so the tests pin the dependent target choice, the "may" on resolution, and that
 * the trigger fires only on its controller's upkeep.
 */
class PucasMischiefScenarioTest : FunSpec({
    val cards = TestCards.all + PucasMischief

    fun driver(): GameTestDriver = GameTestDriver().also {
        it.registerCards(cards)
        it.initMirrorMatch(Deck.of("Island" to 40), skipMulligans = true, startingPlayer = 0)
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.toYourNextUpkeep() {
        passPriorityUntil(Step.UPKEEP, player2)
        passPriorityUntil(Step.UPKEEP, player1)
    }

    fun GameTestDriver.legalTargets(): List<EntityId> =
        (state.pendingDecision as ChooseTargetsDecision).legalTargets.values.flatten()

    fun GameTestDriver.resolveExchange(accept: Boolean) {
        bothPass().error shouldBe null
        (state.pendingDecision is YesNoDecision) shouldBe true
        submitYesNo(player1, accept).error shouldBe null
    }

    fun GameTestDriver.controller(id: EntityId) = state.projectedState.getController(id)

    test("the second target must have mana value at most the first target's") {
        val d = driver()
        val mischief = d.putPermanentOnBattlefield(d.player1, "Puca's Mischief")
        val yours = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val elves = d.putCreatureOnBattlefield(d.player2, "Llanowar Elves")
        val theirBears = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val giant = d.putCreatureOnBattlefield(d.player2, "Hill Giant")
        d.putPermanentOnBattlefield(d.player2, "Island")

        d.toYourNextUpkeep()
        d.legalTargets() shouldContainExactlyInAnyOrder listOf(mischief, yours)
        d.submitTargetSelection(d.player1, listOf(yours)).error shouldBe null
        d.legalTargets() shouldContainExactlyInAnyOrder listOf(elves, theirBears)
        d.legalTargets() shouldNotContain giant
        d.submitTargetSelection(d.player1, listOf(theirBears)).error shouldBe null

        d.resolveExchange(accept = true)
        d.controller(yours) shouldBe d.player2
        d.controller(theirBears) shouldBe d.player1
        d.controller(giant) shouldBe d.player2
    }

    test("the enchantment itself can be traded for a permanent of equal mana value") {
        val d = driver()
        val mischief = d.putPermanentOnBattlefield(d.player1, "Puca's Mischief")
        val giant = d.putCreatureOnBattlefield(d.player2, "Hill Giant")

        d.toYourNextUpkeep()
        d.submitTargetSelection(d.player1, listOf(mischief)).error shouldBe null
        d.legalTargets() shouldContain giant
        d.submitTargetSelection(d.player1, listOf(giant)).error shouldBe null

        d.resolveExchange(accept = true)
        d.controller(mischief) shouldBe d.player2
        d.controller(giant) shouldBe d.player1
    }

    test("declining on resolution leaves control unchanged") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Puca's Mischief")
        val yours = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val theirs = d.putCreatureOnBattlefield(d.player2, "Llanowar Elves")

        d.toYourNextUpkeep()
        d.submitTargetSelection(d.player1, listOf(yours)).error shouldBe null
        d.submitTargetSelection(d.player1, listOf(theirs)).error shouldBe null

        d.resolveExchange(accept = false)
        d.controller(yours) shouldBe d.player1
        d.controller(theirs) shouldBe d.player2
    }

    test("it does not trigger on an opponent's upkeep") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Puca's Mischief")
        d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putCreatureOnBattlefield(d.player2, "Llanowar Elves")

        d.passPriorityUntil(Step.UPKEEP, d.player2)
        (d.state.pendingDecision is ChooseTargetsDecision) shouldBe false
        d.state.stack shouldBe emptyList()
    }
})

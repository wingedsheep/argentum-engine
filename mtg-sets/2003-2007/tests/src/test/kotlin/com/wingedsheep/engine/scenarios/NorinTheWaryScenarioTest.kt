package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.NorinTheWary
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Norin the Wary (TSP #171) — "When a player casts a spell or a creature attacks, exile Norin.
 * Return it to the battlefield under its owner's control at the beginning of the next end step."
 */
class NorinTheWaryScenarioTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + NorinTheWary)
        initMirrorMatch(deck = Deck.of("Mountain" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.castBolt(caster: EntityId, target: EntityId) {
        val bolt = putCardInHand(caster, "Lightning Bolt")
        giveMana(caster, Color.RED, 1)
        castSpell(caster, bolt, listOf(target)).error shouldBe null
    }

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while (state.stack.isNotEmpty() && guard++ < 10) bothPass()
        state.stack.shouldBeEmpty()
    }

    test("an opponent's spell exiles Norin before it resolves, and Norin returns at the next end step") {
        val d = driver()
        val norin = d.putCreatureOnBattlefield(d.player1, "Norin the Wary")

        d.passPriority(d.player1)
        d.castBolt(d.player2, norin)
        d.stackSize shouldBe 2

        d.bothPass()
        withClue("the trigger resolves first, while Lightning Bolt is still on the stack") {
            d.getExile(d.player1) shouldContain norin
            d.getStackSpellNames() shouldBe listOf("Lightning Bolt")
        }
        d.resolveStack()
        d.getExile(d.player1) shouldContain norin

        d.passPriorityUntil(Step.END)
        d.resolveStack()
        d.getCreatures(d.player1) shouldContain norin
        d.getExile(d.player1) shouldNotContain norin
    }

    test("Norin attacking exiles itself and deals no combat damage") {
        val d = driver()
        val norin = d.putCreatureOnBattlefield(d.player1, "Norin the Wary")
        d.removeSummoningSickness(norin)

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(norin), d.player2).error shouldBe null
        d.stackSize shouldBe 1
        d.resolveStack()
        d.getExile(d.player1) shouldContain norin

        d.passPriorityUntil(Step.END)
        d.resolveStack()
        d.getLifeTotal(d.player2) shouldBe 20
        d.getCreatures(d.player1) shouldContain norin
    }

    test("two attackers trigger it twice; the second trigger does nothing and Norin returns once") {
        val d = driver()
        val norin = d.putCreatureOnBattlefield(d.player2, "Norin the Wary")
        val attackers = List(2) { d.putCreatureOnBattlefield(d.player1, "Grizzly Bears") }
        attackers.forEach(d::removeSummoningSickness)

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, attackers, d.player2).error shouldBe null
        withClue("one trigger per attacking creature") { d.stackSize shouldBe 2 }

        d.bothPass()
        d.getExile(d.player2) shouldContain norin
        d.bothPass()
        d.state.stack.shouldBeEmpty()
        d.getExile(d.player2) shouldContain norin

        d.passPriorityUntil(Step.END)
        d.resolveStack()
        d.getCreatures(d.player2) shouldBe listOf(norin)
        d.getExile(d.player2) shouldNotContain norin
    }

    test("a trigger that resolves after Norin went to the graveyard neither exiles nor returns it") {
        val d = driver()
        val norin = d.putCreatureOnBattlefield(d.player1, "Norin the Wary")

        d.castBolt(d.player1, d.player2)
        d.stackSize shouldBe 2
        d.replaceState(d.zones.moveToZone(d.state, norin, Zone.GRAVEYARD).state)

        d.resolveStack()
        d.getGraveyard(d.player1) shouldContain norin

        d.passPriorityUntil(Step.END)
        d.resolveStack()
        d.getGraveyard(d.player1) shouldContain norin
        d.getCreatures(d.player1) shouldNotContain norin
    }

    test("a stolen Norin returns under its owner's control") {
        val d = driver()
        val owner = d.player1
        val thief = d.player2
        val norin = d.putCreatureOnBattlefield(owner, "Norin the Wary")
        d.replaceState(d.state.updateEntity(norin) { it.with(ControllerComponent(thief)) })
        d.state.projectedState.getController(norin) shouldBe thief

        d.castBolt(owner, thief)
        d.resolveStack()
        d.getExile(owner) shouldContain norin

        d.passPriorityUntil(Step.END)
        d.resolveStack()
        d.getCreatures(owner) shouldContain norin
        d.state.projectedState.getController(norin) shouldBe owner
    }

    test("exiled during an end step, Norin stays away until the following turn's end step") {
        val d = driver()
        val norin = d.putCreatureOnBattlefield(d.player1, "Norin the Wary")

        d.passPriorityUntil(Step.END)
        d.castBolt(d.player1, d.player2)
        d.resolveStack()
        d.getExile(d.player1) shouldContain norin

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        d.getExile(d.player1) shouldContain norin

        d.passPriorityUntil(Step.END, d.player2)
        d.resolveStack()
        d.getCreatures(d.player1) shouldContain norin
    }
})

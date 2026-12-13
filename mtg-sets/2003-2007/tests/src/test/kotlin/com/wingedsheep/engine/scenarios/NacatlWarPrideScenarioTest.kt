package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.NacatlWarPride
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Nacatl War-Pride: "must be blocked by exactly one creature if able", and an attack trigger making
 * a tapped and attacking copy per creature the defending player controls, exiled at the next end step.
 */
class NacatlWarPrideScenarioTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + NacatlWarPride)
        initMirrorMatch(deck = Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.tokens(): List<EntityId> = getPermanents(player1).filter {
        state.getEntity(it)?.get<CardComponent>()?.name == NacatlWarPride.name &&
            state.getEntity(it)!!.has<TokenComponent>()
    }

    fun GameTestDriver.attack(): EntityId {
        val pride = putCreatureOnBattlefield(player1, NacatlWarPride.name).also(::removeSummoningSickness)
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, listOf(pride), player2).outcome shouldBe Outcome.Done
        return pride
    }

    test("makes a tapped, attacking copy per creature the defender controls, gone at the end step") {
        val d = driver()
        repeat(3) { d.putCreatureOnBattlefield(d.player2, "Grizzly Bears") }
        d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.attack()
        d.bothPass()

        d.tokens() shouldHaveSize 3
        d.stackSize shouldBe 0
        d.tokens().forEach {
            d.state.getEntity(it)!!.has<TappedComponent>() shouldBe true
            d.state.getEntity(it)!!.get<AttackingComponent>()?.defenderId shouldBe d.player2
        }

        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        val suggested = d.legalActions(d.player2).firstNotNullOf { it.mandatoryBlockerAssignments }
        d.declareBlockers(d.player2, suggested).outcome shouldBe Outcome.Done
        d.passPriorityUntil(Step.END)
        while (d.stackSize > 0) d.bothPass()
        d.tokens().shouldBeEmpty()
    }

    test("the original and its copies each need exactly one blocker") {
        val d = driver()
        val a = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val b = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val pride = d.attack()
        d.bothPass()
        val (first, second) = d.tokens()
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)

        withClue("a double-block wastes a creature that could block another one alone") {
            d.declareBlockers(d.player2, mapOf(a to listOf(pride), b to listOf(pride))).outcome shouldNotBe Outcome.Done
        }
        d.declareBlockers(d.player2, mapOf(a to listOf(first))).outcome shouldNotBe Outcome.Done
        d.declareBlockers(d.player2, mapOf(a to listOf(first), b to listOf(second))).outcome shouldBe Outcome.Done
    }

    test("killed in response, it still makes copies of itself") {
        val d = driver()
        repeat(2) { d.putCreatureOnBattlefield(d.player2, "Grizzly Bears") }
        val bolt = d.putCardInHand(d.player1, "Lightning Bolt")
        val pride = d.attack()
        d.giveMana(d.player1, com.wingedsheep.sdk.core.Color.RED, 1)
        d.castSpell(d.player1, bolt, listOf(pride)).error shouldBe null
        d.bothPass()
        d.findPermanent(d.player1, NacatlWarPride.name) shouldBe null
        d.bothPass()

        d.tokens() shouldHaveSize 2
        d.tokens().forEach { d.state.getEntity(it)!!.has<AttackingComponent>() shouldBe true }
    }

    test("become a copy of something else and then killed, it makes copies of that") {
        val d = driver()
        repeat(2) { d.putCreatureOnBattlefield(d.player2, "Grizzly Bears") }
        val bolt = d.putCardInHand(d.player1, "Lightning Bolt")
        val pride = d.attack()
        val bears = d.state.getEntity(d.getCreatures(d.player2).first())!!.get<CardComponent>()!!
        val own = d.state.getEntity(pride)!!.get<CardComponent>()!!
        d.replaceState(d.state.updateEntity(pride) { it.with(bears.copy(ownerId = own.ownerId)) })
        d.giveMana(d.player1, com.wingedsheep.sdk.core.Color.RED, 1)
        d.castSpell(d.player1, bolt, listOf(pride)).error shouldBe null
        d.bothPass()
        d.bothPass()

        d.tokens().shouldBeEmpty()
        d.getCreatures(d.player1) shouldHaveSize 2
    }

    test("a defender with no creatures means no tokens") {
        val d = driver()
        d.attack()
        d.bothPass()
        d.tokens().shouldBeEmpty()
    }
})

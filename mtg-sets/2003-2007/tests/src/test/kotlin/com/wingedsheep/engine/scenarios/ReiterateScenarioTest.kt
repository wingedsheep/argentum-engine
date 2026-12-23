package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.Reiterate
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Reiterate (TSP #175) — {1}{R}{R} Instant.
 * "Buyback {3}. Copy target instant or sorcery spell. You may choose new targets for the copy."
 */
class ReiterateScenarioTest : FunSpec({

    val xBurn = card("Test Reiterate X Burn") {
        manaCost = "{X}{R}"
        typeLine = "Sorcery"
        spell {
            val t = target(Targets.Any)
            effect = Effects.DealDamage(DynamicAmount.XValue, t)
        }
    }

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(Reiterate, xBurn))
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.castBolt(at: EntityId): EntityId {
        val bolt = putCardInHand(player1, "Lightning Bolt")
        giveMana(player1, Color.RED, 1)
        castSpellWithTargets(player1, bolt, listOf(ChosenTarget.Player(at))).error shouldBe null
        return bolt
    }

    fun GameTestDriver.castReiterate(card: EntityId, spell: EntityId, buyback: Boolean): ExecutionResult =
        submit(
            CastSpell(
                player1,
                card,
                targets = listOf(ChosenTarget.Spell(spell)),
                paymentStrategy = PaymentStrategy.FromPool,
                declaredCostSlot = if (buyback) ChoiceSlot.BOUGHT_BACK else null,
            )
        )

    /** Resolve the top of the stack, which must ask for a copy's new targets, and answer it. */
    fun GameTestDriver.resolveCopying(newTargets: List<EntityId>) {
        bothPass()
        (state.pendingDecision is ChooseTargetsDecision) shouldBe true
        submitTargetSelection(player1, newTargets).error shouldBe null
    }

    test("without buyback the copy can be retargeted and Reiterate goes to the graveyard") {
        val d = driver()
        val bolt = d.castBolt(at = d.player1)
        val reiterate = d.putCardInHand(d.player1, "Reiterate")
        d.giveMana(d.player1, Color.RED, 3)
        d.castReiterate(reiterate, bolt, buyback = false).error shouldBe null

        d.resolveCopying(listOf(d.player2))
        d.getGraveyard(d.player1) shouldContain reiterate
        d.getHand(d.player1) shouldNotContain reiterate

        d.bothPass()
        withClue("the copy resolves first, at its new target") {
            d.getLifeTotal(d.player2) shouldBe 17
            d.getLifeTotal(d.player1) shouldBe 20
        }
        d.bothPass()
        d.getLifeTotal(d.player1) shouldBe 17
        d.stackSize shouldBe 0
    }

    test("buyback costs {3} more and returns Reiterate to hand, where it can copy the same spell again") {
        val d = driver()
        val bolt = d.castBolt(at = d.player2)
        val reiterate = d.putCardInHand(d.player1, "Reiterate")
        d.giveMana(d.player1, Color.RED, 5)
        withClue("five mana can't pay {1}{R}{R} plus {3}") {
            d.castReiterate(reiterate, bolt, buyback = true).error shouldNotBe null
        }
        d.giveMana(d.player1, Color.RED, 1)
        d.castReiterate(reiterate, bolt, buyback = true).error shouldBe null
        d.resolveCopying(emptyList())
        d.getHand(d.player1) shouldContain reiterate
        d.getGraveyard(d.player1) shouldNotContain reiterate

        d.giveMana(d.player1, Color.RED, 3)
        d.castReiterate(reiterate, bolt, buyback = false).error shouldBe null
        d.resolveCopying(emptyList())
        d.getGraveyard(d.player1) shouldContain reiterate

        repeat(3) { d.bothPass() }
        d.stackSize shouldBe 0
        d.getLifeTotal(d.player2) shouldBe 11
    }

    test("the copy keeps the value of X") {
        val d = driver()
        val burn = d.putCardInHand(d.player1, xBurn.name)
        d.giveMana(d.player1, Color.RED, 5)
        d.submit(
            CastSpell(
                d.player1,
                burn,
                targets = listOf(ChosenTarget.Player(d.player1)),
                xValue = 4,
                paymentStrategy = PaymentStrategy.FromPool,
            )
        ).error shouldBe null
        val reiterate = d.putCardInHand(d.player1, "Reiterate")
        d.giveMana(d.player1, Color.RED, 3)
        d.castReiterate(reiterate, burn, buyback = false).error shouldBe null

        d.resolveCopying(listOf(d.player2))
        d.bothPass()
        d.getLifeTotal(d.player2) shouldBe 16
        d.getLifeTotal(d.player1) shouldBe 20
    }

    test("a copy of a bought-back Reiterate copies its target too, then ceases to exist") {
        val d = driver()
        val bolt = d.castBolt(at = d.player2)
        val first = d.putCardInHand(d.player1, "Reiterate")
        val second = d.putCardInHand(d.player1, "Reiterate")
        d.giveMana(d.player1, Color.RED, 12)
        d.castReiterate(first, bolt, buyback = true).error shouldBe null
        d.castReiterate(second, first, buyback = true).error shouldBe null

        d.resolveCopying(emptyList())
        d.getHand(d.player1) shouldContain second
        val handSize = d.getHand(d.player1).size

        // The copied Reiterate resolves, copying the Bolt.
        d.resolveCopying(emptyList())
        withClue("the copy's copied buyback puts nothing into a hand") {
            d.getHand(d.player1).size shouldBe handSize
            d.getHand(d.player1) shouldNotContain first
        }
        d.stackSize shouldBe 3
        d.bothPass()
        d.getLifeTotal(d.player2) shouldBe 17

        // The original Reiterate resolves, copying the Bolt again.
        d.resolveCopying(emptyList())
        d.getHand(d.player1) shouldContain first
        repeat(2) { d.bothPass() }
        d.stackSize shouldBe 0
        d.getLifeTotal(d.player2) shouldBe 11
    }
})

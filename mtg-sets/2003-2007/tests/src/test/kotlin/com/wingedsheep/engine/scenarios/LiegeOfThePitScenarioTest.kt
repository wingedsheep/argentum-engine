package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.DamageDealtEvent
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.TurnFaceUp
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.LiegeOfThePit
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CantBeSacrificed
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Liege of the Pit (TSP #113): "At the beginning of your upkeep, sacrifice a creature other than
 * this creature. If you can't, this creature deals 7 damage to you. Morph {B}{B}{B}{B}"
 *
 * Covers the mandatory sacrifice, each way it can be impossible, and the face-down Liege.
 */
class LiegeOfThePitScenarioTest : FunSpec({

    val lock = card("Liege Test Lock") {
        manaCost = "{3}"
        typeLine = "Enchantment"
        oracleText = "Creatures you control can't be sacrificed."
        staticAbility { ability = CantBeSacrificed(GroupFilter.AllCreaturesYouControl) }
    }
    val kill = card("Liege Test Kill") {
        manaCost = "{B}"
        typeLine = "Instant"
        oracleText = "Destroy target creature."
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.Destroy(t)
        }
    }

    fun setup(): Pair<GameTestDriver, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(LiegeOfThePit, lock, kill))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver to driver.activePlayer!!
    }

    fun GameTestDriver.toUpkeepOf(player: EntityId) = passPriorityUntil(Step.UPKEEP, player)

    test("you must sacrifice another creature you control, and take no damage") {
        val (driver, me) = setup()
        val liege = driver.putCreatureOnBattlefield(me, "Liege of the Pit")
        val first = driver.putCreatureOnBattlefield(me, "Centaur Courser")
        val second = driver.putCreatureOnBattlefield(me, "Centaur Courser")
        driver.putCreatureOnBattlefield(driver.getOpponent(me), "Centaur Courser")

        driver.toUpkeepOf(me)
        driver.bothPass()

        val decision = driver.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        withClue("neither the Liege nor the opponent's creature is offered, and declining isn't either") {
            decision.options shouldContainExactlyInAnyOrder listOf(first, second)
            decision.minSelections shouldBe 1
        }
        driver.submitCardSelection(me, listOf(first)).error shouldBe null

        driver.getGraveyard(me).contains(first) shouldBe true
        driver.getCreatures(me) shouldContainExactlyInAnyOrder listOf(liege, second)
        driver.getLifeTotal(me) shouldBe 20
    }

    test("with no other creature it deals 7 damage to you, even if it left in response") {
        val (driver, me) = setup()
        val liege = driver.putCreatureOnBattlefield(me, "Liege of the Pit")

        driver.toUpkeepOf(me)
        val spell = driver.putCardInHand(me, "Liege Test Kill")
        driver.giveMana(me, Color.BLACK, 1)
        driver.castSpell(me, spell, listOf(liege)).error shouldBe null
        driver.bothPass()
        driver.getGraveyard(me).contains(liege) shouldBe true
        driver.getLifeTotal(me) shouldBe 20

        driver.bothPass()
        driver.getLifeTotal(me) shouldBe 13
        driver.events.filterIsInstance<DamageDealtEvent>().last().sourceId shouldBe liege
    }

    test("a creature that can't be sacrificed counts as not being able to") {
        val (driver, me) = setup()
        val liege = driver.putCreatureOnBattlefield(me, "Liege of the Pit")
        val courser = driver.putCreatureOnBattlefield(me, "Centaur Courser")
        driver.putPermanentOnBattlefield(me, "Liege Test Lock")

        driver.toUpkeepOf(me)
        driver.bothPass()

        driver.getCreatures(me) shouldContainExactlyInAnyOrder listOf(liege, courser)
        driver.getLifeTotal(me) shouldBe 13
    }

    test("two Lieges are sacrificed to each other") {
        val (driver, me) = setup()
        val first = driver.putCreatureOnBattlefield(me, "Liege of the Pit")
        val second = driver.putCreatureOnBattlefield(me, "Liege of the Pit")

        driver.toUpkeepOf(me)
        driver.state.stack.size shouldBe 2
        driver.bothPass()
        withClue("the other Liege was the only creature it could take") {
            driver.getCreatures(me).size shouldBe 1
        }
        driver.bothPass()

        driver.getGraveyard(me).filter { it == first || it == second } shouldContainExactlyInAnyOrder
            listOf(first, second)
        driver.getLifeTotal(me) shouldBe 20
    }

    test("face down it has no upkeep trigger; turned up for {B}{B}{B}{B} it is a 7/7") {
        val (driver, me) = setup()
        val liege = driver.putCardInHand(me, "Liege of the Pit")
        driver.giveColorlessMana(me, 3)
        driver.submitSuccess(CastSpell(me, liege, castFaceDown = true, paymentStrategy = PaymentStrategy.FromPool))
        driver.bothPass()
        driver.state.projectedState.getPower(liege) shouldBe 2

        driver.toUpkeepOf(me)
        driver.state.stack.size shouldBe 0

        driver.giveMana(me, Color.BLACK, 4)
        driver.submitSuccess(TurnFaceUp(playerId = me, sourceId = liege, paymentStrategy = PaymentStrategy.FromPool))
        driver.state.projectedState.getPower(liege) shouldBe 7
        withClue("the beginning of upkeep has already passed") {
            driver.state.stack.size shouldBe 0
        }
        driver.getLifeTotal(me) shouldBe 20
    }
})

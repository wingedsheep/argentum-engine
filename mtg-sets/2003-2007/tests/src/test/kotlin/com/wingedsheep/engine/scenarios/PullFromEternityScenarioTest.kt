package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.SuspendedComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.AncestralVision
import com.wingedsheep.mtg.sets.definitions.tsp.cards.PullFromEternity
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Pull from Eternity (TSP #35): "Put target face-up exiled card into its owner's graveyard."
 *
 * Covers which exiled cards are legal targets, whose graveyard the card reaches, and that a
 * suspended card pulled out of exile is never cast.
 */
class PullFromEternityScenarioTest : FunSpec({

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(PullFromEternity, AncestralVision))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return Triple(driver, me, driver.getOpponent(me))
    }

    fun GameTestDriver.suspendedVision(owner: EntityId, counters: Int): EntityId {
        val vision = putCardInExile(owner, "Ancestral Vision")
        replaceState(
            state.updateEntity(vision) {
                it.with(SuspendedComponent).with(CountersComponent().withAdded(CounterType.TIME, counters))
            }
        )
        return vision
    }

    test("puts an opponent's suspended card into that opponent's graveyard without its time counters") {
        val (driver, me, opponent) = setup()
        val vision = driver.suspendedVision(opponent, counters = 3)

        val pull = driver.putCardInHand(me, "Pull from Eternity")
        driver.giveMana(me, Color.WHITE, 1)
        driver.castSpellWithTargets(me, pull, listOf(ChosenTarget.Card(vision, opponent, Zone.EXILE))).error shouldBe null
        driver.bothPass()

        driver.getExile(opponent) shouldNotContain vision
        driver.getGraveyard(opponent) shouldContain vision
        driver.getGraveyard(me) shouldNotContain vision
        driver.state.getEntity(vision)?.has<SuspendedComponent>() shouldBe false
        (driver.state.getEntity(vision)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0) shouldBe 0
        withClue("suspend's cast ability doesn't trigger") {
            driver.state.stack.size shouldBe 0
        }
    }

    test("offers face-up exiled cards of every owner and never a face-down one") {
        val (driver, me, opponent) = setup()
        val mine = driver.putCardInExile(me, "Plains")
        val theirs = driver.putCardInExile(opponent, "Plains")
        val myFaceDown = driver.putCardInExile(me, "Plains")
        val theirFaceDown = driver.putCardInExile(opponent, "Plains")
        listOf(myFaceDown, theirFaceDown).forEach { card ->
            driver.replaceState(driver.state.updateEntity(card) { it.with(FaceDownComponent) })
        }

        val pull = driver.putCardInHand(me, "Pull from Eternity")
        driver.giveMana(me, Color.WHITE, 1)
        val offered = driver.legalActions(me)
            .filter { (it.action as? CastSpell)?.cardId == pull }
            .flatMap { it.targetRequirements?.firstOrNull()?.validTargets ?: it.validTargets.orEmpty() }
        offered shouldContainExactlyInAnyOrder listOf(mine, theirs)

        withClue("a face-down card is rejected even when the client names it") {
            driver.castSpellWithTargets(
                me, pull, listOf(ChosenTarget.Card(theirFaceDown, opponent, Zone.EXILE))
            ).error shouldNotBe null
        }
        driver.getExile(opponent) shouldContain theirFaceDown
    }

    test("in response to suspend's last ability, it stops the card from being cast") {
        val (driver, me, opponent) = setup()
        val vision = driver.suspendedVision(opponent, counters = 1)

        driver.passPriorityUntil(Step.UPKEEP, opponent)
        withClue("the countdown trigger is waiting") {
            driver.state.stack.size shouldBe 1
        }
        driver.bothPass()
        withClue("the last counter is gone and the cast trigger is waiting") {
            driver.state.stack.size shouldBe 1
            driver.getExile(opponent) shouldContain vision
        }

        val pull = driver.putCardInHand(me, "Pull from Eternity")
        driver.giveMana(me, Color.WHITE, 1)
        driver.passPriority(opponent)
        driver.castSpellWithTargets(me, pull, listOf(ChosenTarget.Card(vision, opponent, Zone.EXILE))).error shouldBe null
        driver.bothPass()
        driver.getGraveyard(opponent) shouldContain vision

        driver.bothPass()
        driver.pendingDecision shouldBe null
        driver.state.stack.size shouldBe 0
        driver.getGraveyard(opponent) shouldContain vision
    }
})

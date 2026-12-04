package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.ControlChangedEvent
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

/**
 * An "until end of turn" control effect ending in the cleanup step (CR 514.2) is a control change:
 * the cleanup publishes a [ControlChangedEvent] for it, so "when you lose control of …" triggers
 * fire on the natural revert (Ogre Geargrabber). A permanent another, still-running steal holds
 * doesn't change hands, so it stays silent.
 */
class CleanupControlRevertEventTest : FunSpec({

    val threaten = card("Threaten Test") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        oracleText = "Gain control of target creature until end of turn."
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.GainControl(t, Duration.EndOfTurn)
        }
    }
    val steal = card("Steal Test") {
        manaCost = "{0}"
        typeLine = "Instant"
        oracleText = "Gain control of target creature."
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.GainControl(t)
        }
    }
    val bear = CardDefinition.creature("Revert Bear", ManaCost.parse("{1}{G}"), emptySet(), 2, 2)

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(threaten, steal, bear))
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        return Triple(driver, me, driver.getOpponent(me))
    }

    fun GameTestDriver.cast(player: EntityId, name: String, target: EntityId) {
        val spell = putCardInHand(player, name)
        castSpell(player, spell, targets = listOf(target)).outcome shouldBe Outcome.Done
        bothPass()
    }

    /** Pass out of the end step and return the events of the step change into cleanup. */
    fun GameTestDriver.passIntoCleanup(): List<GameEvent> {
        passPriorityUntil(Step.END)
        return bothPass().events
    }

    test("the steal ending in cleanup emits a control change back to the owner") {
        val (driver, me, opponent) = setup()
        val creature = driver.putCreatureOnBattlefield(opponent, "Revert Bear")
        driver.cast(me, "Threaten Test", creature)
        driver.state.projectedState.getController(creature) shouldBe me

        val reverts = driver.passIntoCleanup().filterIsInstance<ControlChangedEvent>()

        reverts shouldBe listOf(ControlChangedEvent(creature, "Revert Bear", me, opponent))
        driver.state.projectedState.getController(creature) shouldBe opponent
    }

    test("a permanent a later, lasting steal still holds doesn't change hands, so no event") {
        val (driver, me, opponent) = setup()
        val creature = driver.putCreatureOnBattlefield(opponent, "Revert Bear")
        driver.cast(me, "Threaten Test", creature)
        // The opponent takes it back for good; my "until end of turn" steal is now overridden.
        driver.passPriority(me)
        val spell = driver.putCardInHand(opponent, "Steal Test")
        driver.castSpell(opponent, spell, targets = listOf(creature)).outcome shouldBe Outcome.Done
        driver.bothPass()
        driver.state.projectedState.getController(creature) shouldBe opponent

        driver.passIntoCleanup().filterIsInstance<ControlChangedEvent>().shouldBeEmpty()
        driver.state.projectedState.getController(creature) shouldBe opponent
    }
})

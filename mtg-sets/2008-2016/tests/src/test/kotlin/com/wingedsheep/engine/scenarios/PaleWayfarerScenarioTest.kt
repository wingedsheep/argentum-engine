package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.shm.cards.PaleWayfarer
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Pale Wayfarer (SHM) — {5}{W}{W} 4/4 Creature — Spirit Giant
 *
 * "{2}{W}{W}, {Q}: Target creature gains protection from the color of its controller's choice
 *  until end of turn. ({Q} is the untap symbol.)"
 *
 * The color is picked by the **target's controller**, not the Wayfarer's — so aiming it at an
 * opponent's creature hands that opponent the choice.
 */
class PaleWayfarerScenarioTest : FunSpec({

    data class Setup(val driver: GameTestDriver, val you: EntityId, val opponent: EntityId, val wayfarer: EntityId)

    fun setup(): Setup {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(PaleWayfarer))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val you = driver.activePlayer!!
        val wayfarer = driver.putCreatureOnBattlefield(you, "Pale Wayfarer")
        repeat(4) { driver.putLandOnBattlefield(you, "Plains") }
        driver.removeSummoningSickness(wayfarer)
        driver.tapPermanent(wayfarer)
        return Setup(driver, you, driver.getOpponent(you), wayfarer)
    }

    fun Setup.activateOn(target: EntityId) {
        driver.submit(
            ActivateAbility(
                playerId = you,
                sourceId = wayfarer,
                abilityId = PaleWayfarer.script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(target))
            )
        ).outcome shouldBe Outcome.Done
        withClue("paying {Q} untaps the Wayfarer") {
            driver.state.getEntity(wayfarer)!!.has<TappedComponent>() shouldBe false
        }
        driver.bothPass()
    }

    test("an opponent's creature: its controller picks the color") {
        val s = setup()
        val courser = s.driver.putCreatureOnBattlefield(s.opponent, "Centaur Courser")
        s.activateOn(courser)

        val decision = s.driver.pendingDecision
        decision.shouldBeInstanceOf<ChooseColorDecision>()
        withClue("the creature's controller is asked, not the Wayfarer's") {
            decision.playerId shouldBe s.opponent
        }
        s.driver.submitDecision(s.opponent, ColorChosenResponse(decision.id, Color.WHITE))

        val projected = s.driver.state.projectedState
        projected.hasKeyword(courser, "PROTECTION_FROM_WHITE") shouldBe true
        projected.hasKeyword(courser, "PROTECTION_FROM_GREEN") shouldBe false
    }

    test("your own creature: you pick the color") {
        val s = setup()
        val lions = s.driver.putCreatureOnBattlefield(s.you, "Savannah Lions")
        s.activateOn(lions)

        val decision = s.driver.pendingDecision
        decision.shouldBeInstanceOf<ChooseColorDecision>()
        decision.playerId shouldBe s.you
        s.driver.submitDecision(s.you, ColorChosenResponse(decision.id, Color.RED))

        s.driver.state.projectedState.hasKeyword(lions, "PROTECTION_FROM_RED") shouldBe true
    }
})

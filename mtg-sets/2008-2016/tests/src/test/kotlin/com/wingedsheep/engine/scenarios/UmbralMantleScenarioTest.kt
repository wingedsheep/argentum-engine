package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.shm.cards.UmbralMantle
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Umbral Mantle — {3} Artifact — Equipment (Shadowmoor #267)
 *
 * "Equipped creature has "{3}, {Q}: This creature gets +2/+2 until end of turn."
 *  Equip {0}"
 *
 * Pins that the granted {Q} ability untaps the equipped creature and pumps it, and that it can't be
 * activated while the creature is untapped.
 */
class UmbralMantleScenarioTest : FunSpec({

    fun equipAbilityId() = UmbralMantle.activatedAbilities.single().id

    fun grantedAbilityId() =
        UmbralMantle.staticAbilities.filterIsInstance<GrantActivatedAbility>().single().ability.id

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(UmbralMantle)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 30), startingLife = 20)
        val p1 = driver.activePlayer!!
        val mantle = driver.putPermanentOnBattlefield(p1, "Umbral Mantle")
        val courser = driver.putCreatureOnBattlefield(p1, "Centaur Courser") // 3/3
        // {Q} is gated by summoning sickness just like {T} (CR 302.6).
        driver.removeSummoningSickness(courser)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        driver.submit(
            ActivateAbility(
                playerId = p1,
                sourceId = mantle,
                abilityId = equipAbilityId(),
                targets = listOf(ChosenTarget.Permanent(courser))
            )
        ).outcome shouldBe Outcome.Done
        driver.bothPass()
        driver.state.getEntity(mantle)?.get<AttachedToComponent>()?.targetId shouldBe courser
        return Triple(driver, p1, courser)
    }

    test("equip {0} attaches for free and the granted {3}, {Q} untaps the creature and gives +2/+2") {
        val (driver, p1, courser) = setup()
        driver.tapPermanent(courser)
        driver.giveColorlessMana(p1, 3)

        driver.submit(
            ActivateAbility(playerId = p1, sourceId = courser, abilityId = grantedAbilityId())
        ).outcome shouldBe Outcome.Done
        driver.bothPass()

        driver.isTapped(courser) shouldBe false
        driver.state.projectedState.getPower(courser) shouldBe 5
        driver.state.projectedState.getToughness(courser) shouldBe 5
    }

    test("the {Q} cost can't be paid while the equipped creature is untapped") {
        val (driver, p1, courser) = setup()
        driver.giveColorlessMana(p1, 3)

        driver.submit(
            ActivateAbility(playerId = p1, sourceId = courser, abilityId = grantedAbilityId())
        ).error shouldNotBe null
        driver.state.projectedState.getPower(courser) shouldBe 3
    }
})

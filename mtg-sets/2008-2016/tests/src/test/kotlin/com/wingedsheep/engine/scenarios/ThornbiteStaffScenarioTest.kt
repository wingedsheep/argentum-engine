package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.ThornbiteStaff
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Thornbite Staff (MOR #145) — "Equipped creature has "{2}, {T}: This creature deals 1 damage to any
 * target" and "Whenever a creature dies, untap this creature." / Whenever a Shaman creature enters, you
 * may attach this Equipment to it. / Equip {4}"
 *
 * Pins the granted death trigger: "this creature" is the equipped host, so a ping that kills a creature
 * untaps the host that just tapped to fire it — while a ping that kills nothing leaves it tapped.
 */
class ThornbiteStaffScenarioTest : FunSpec({

    // Equip {4} is the Staff's only printed activated ability.
    fun equipAbilityId() = ThornbiteStaff.activatedAbilities.single().id

    fun grantedPingAbilityId() =
        ThornbiteStaff.staticAbilities.filterIsInstance<GrantActivatedAbility>().single().ability.id

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while (pendingDecision == null && stackSize > 0 && guard++ < 20) {
            passPriority(state.priorityPlayerId!!)
        }
    }

    /** A game with the Staff equipped to p1's untapped Centaur Courser (3/3). */
    fun equippedGame(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(ThornbiteStaff))
        driver.initMirrorMatch(deck = Deck.of("Forest" to 30), startingLife = 20)
        val p1 = driver.activePlayer!!
        val staff = driver.putPermanentOnBattlefield(p1, "Thornbite Staff")
        val courser = driver.putCreatureOnBattlefield(p1, "Centaur Courser")
        driver.removeSummoningSickness(courser)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        driver.giveColorlessMana(p1, 4)
        driver.submit(
            ActivateAbility(
                playerId = p1,
                sourceId = staff,
                abilityId = equipAbilityId(),
                targets = listOf(ChosenTarget.Permanent(courser))
            )
        ).outcome shouldBe Outcome.Done
        driver.resolveStack()
        driver.state.getEntity(staff)?.get<AttachedToComponent>()?.targetId shouldBe courser
        return Triple(driver, staff, courser)
    }

    test("pinging a creature to death untaps the equipped creature, so it can ping again") {
        val (driver, staff, courser) = equippedGame()
        val p1 = driver.activePlayer!!
        val opponent = driver.getOpponent(p1)
        val firstLions = driver.putCreatureOnBattlefield(opponent, "Savannah Lions") // 1/1
        val secondLions = driver.putCreatureOnBattlefield(opponent, "Savannah Lions")

        driver.giveColorlessMana(p1, 2)
        driver.submit(
            ActivateAbility(
                playerId = p1,
                sourceId = courser,
                abilityId = grantedPingAbilityId(),
                targets = listOf(ChosenTarget.Permanent(firstLions))
            )
        ).outcome shouldBe Outcome.Done
        withClue("The {T} cost tapped the host") { driver.isTapped(courser) shouldBe true }
        driver.resolveStack()

        withClue("The Lions died, and the granted death trigger untapped the host, not the Staff") {
            driver.state.getBattlefield().contains(firstLions) shouldBe false
            driver.isTapped(courser) shouldBe false
            driver.isTapped(staff) shouldBe false
        }

        driver.giveColorlessMana(p1, 2)
        driver.submit(
            ActivateAbility(
                playerId = p1,
                sourceId = courser,
                abilityId = grantedPingAbilityId(),
                targets = listOf(ChosenTarget.Permanent(secondLions))
            )
        ).outcome shouldBe Outcome.Done
        driver.resolveStack()
        driver.state.getBattlefield().contains(secondLions) shouldBe false
        driver.isTapped(courser) shouldBe false
    }

    test("a ping that kills nothing leaves the equipped creature tapped") {
        val (driver, _, courser) = equippedGame()
        val p1 = driver.activePlayer!!
        val opponent = driver.getOpponent(p1)

        driver.giveColorlessMana(p1, 2)
        driver.submit(
            ActivateAbility(
                playerId = p1,
                sourceId = courser,
                abilityId = grantedPingAbilityId(),
                targets = listOf(ChosenTarget.Player(opponent))
            )
        ).outcome shouldBe Outcome.Done
        driver.resolveStack()

        driver.getLifeTotal(opponent) shouldBe 19
        driver.isTapped(courser) shouldBe true
    }
})

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.EmblemActivatedAbilityComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.som.cards.KothOfTheHammer
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Koth of the Hammer {2}{R}{R} — Legendary Planeswalker — Koth (loyalty 3)
 *   +1: Untap target Mountain. It becomes a 4/4 red Elemental creature until end of turn. It's still a land.
 *   −2: Add {R} for each Mountain you control.
 *   −5: You get an emblem with "Mountains you control have '{T}: This land deals 1 damage to any target.'"
 */
class KothOfTheHammerScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(KothOfTheHammer))
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun putKoth(driver: GameTestDriver, playerId: EntityId, loyalty: Int): EntityId {
        val koth = driver.putPermanentOnBattlefield(playerId, "Koth of the Hammer")
        driver.addComponent(koth, CountersComponent(mapOf(CounterType.LOYALTY to loyalty)))
        return koth
    }

    val abilities = KothOfTheHammer.script.activatedAbilities

    test("+1 untaps the target Mountain and makes it a 4/4 red Elemental creature that is still a land") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val mountain = driver.putLandOnBattlefield(me, "Mountain")
        driver.tapPermanent(mountain)
        val koth = putKoth(driver, me, 3)

        driver.submitSuccess(
            ActivateAbility(
                playerId = me,
                sourceId = koth,
                abilityId = abilities[0].id,
                targets = listOf(ChosenTarget.Permanent(mountain))
            )
        )
        driver.bothPass()

        val projected = driver.state.projectedState
        withClue("untapped") { driver.isTapped(mountain) shouldBe false }
        projected.isCreature(mountain) shouldBe true
        withClue("still a land") { projected.hasType(mountain, "LAND") shouldBe true }
        projected.hasSubtype(mountain, "Mountain") shouldBe true
        projected.hasSubtype(mountain, "Elemental") shouldBe true
        projected.getPower(mountain) shouldBe 4
        projected.getToughness(mountain) shouldBe 4
        projected.hasColor(mountain, Color.RED) shouldBe true
        driver.state.getEntity(koth)!!.get<CountersComponent>()!!.getCount(CounterType.LOYALTY) shouldBe 4
    }

    test("−2 adds {R} for each Mountain you control, not the opponent's") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opp = driver.getOpponent(me)
        repeat(3) { driver.putLandOnBattlefield(me, "Mountain") }
        driver.putLandOnBattlefield(opp, "Mountain")
        val koth = putKoth(driver, me, 3)

        driver.submitSuccess(ActivateAbility(playerId = me, sourceId = koth, abilityId = abilities[1].id))
        driver.bothPass()

        driver.state.getEntity(me)!!.get<ManaPoolComponent>()!!.red shouldBe 3
        driver.state.getEntity(koth)!!.get<CountersComponent>()!!.getCount(CounterType.LOYALTY) shouldBe 1
    }

    test("−5 emblem: a Mountain you control taps to deal 1 damage to any target") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opp = driver.getOpponent(me)
        val koth = putKoth(driver, me, 5)
        driver.submitSuccess(ActivateAbility(playerId = me, sourceId = koth, abilityId = abilities[2].id))
        driver.bothPass()

        val grantIds = driver.state.entities.values
            .mapNotNull { it.get<EmblemActivatedAbilityComponent>() }
            .flatMap { grant -> grant.abilities.map { it.id } }
        withClue("the emblem exists") { grantIds.size shouldBe 1 }

        // A Mountain that arrives after the emblem still gets the ability.
        val mountain = driver.putLandOnBattlefield(me, "Mountain")

        driver.submitSuccess(
            ActivateAbility(
                playerId = me,
                sourceId = mountain,
                abilityId = grantIds.single(),
                targets = listOf(ChosenTarget.Player(opp))
            )
        )
        driver.bothPass()

        driver.isTapped(mountain) shouldBe true
        driver.getLifeTotal(opp) shouldBe 19
    }
})

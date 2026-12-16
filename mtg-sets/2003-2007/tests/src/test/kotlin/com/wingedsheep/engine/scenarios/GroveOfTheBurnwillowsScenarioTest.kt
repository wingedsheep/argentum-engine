package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.GroveOfTheBurnwillows
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Grove of the Burnwillows (FUT #176)
 * Land
 * {T}: Add {C}.
 * {T}: Add {R} or {G}. Each opponent gains 1 life.
 *
 * The life gain is part of the coloured mana ability's effect, so it must happen on a manual
 * activation and when the auto-pay solver taps the Grove for a spell — but never for {C}.
 */
class GroveOfTheBurnwillowsScenarioTest : FunSpec({

    val colorlessAbilityId = GroveOfTheBurnwillows.activatedAbilities[0].id
    val redAbilityId = GroveOfTheBurnwillows.activatedAbilities[1].id
    val greenAbilityId = GroveOfTheBurnwillows.activatedAbilities[2].id

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(GroveOfTheBurnwillows)
        driver.initMirrorMatch(
            deck = Deck.of("Plains" to 20, "Island" to 20),
            startingLife = 20
        )
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    test("tapping for {R} adds red mana and each opponent gains 1 life") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        val grove = driver.putPermanentOnBattlefield(me, "Grove of the Burnwillows")

        val result = driver.submit(ActivateAbility(playerId = me, sourceId = grove, abilityId = redAbilityId))
        result.outcome shouldBe Outcome.Done

        driver.isTapped(grove) shouldBe true
        driver.state.getEntity(me)?.get<ManaPoolComponent>()?.red shouldBe 1
        driver.getLifeTotal(opponent) shouldBe 21
        driver.getLifeTotal(me) shouldBe 20
    }

    test("tapping for {G} adds green mana and each opponent gains 1 life") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        val grove = driver.putPermanentOnBattlefield(me, "Grove of the Burnwillows")

        val result = driver.submit(ActivateAbility(playerId = me, sourceId = grove, abilityId = greenAbilityId))
        result.outcome shouldBe Outcome.Done

        driver.state.getEntity(me)?.get<ManaPoolComponent>()?.green shouldBe 1
        driver.getLifeTotal(opponent) shouldBe 21
        driver.getLifeTotal(me) shouldBe 20
    }

    test("tapping for {C} gives no opponent life") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        val grove = driver.putPermanentOnBattlefield(me, "Grove of the Burnwillows")

        val result = driver.submit(ActivateAbility(playerId = me, sourceId = grove, abilityId = colorlessAbilityId))
        result.outcome shouldBe Outcome.Done

        driver.state.getEntity(me)?.get<ManaPoolComponent>()?.colorless shouldBe 1
        driver.getLifeTotal(opponent) shouldBe 20
    }

    test("auto-tapping the Grove for {R} to cast a spell makes each opponent gain 1 life") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        // The Grove is the only red source, so the solver must tap it for {R}.
        val grove = driver.putPermanentOnBattlefield(me, "Grove of the Burnwillows")
        val scout = driver.putCardInHand(me, "Test Goblin Scout")

        val result = driver.castSpell(me, scout)
        result.outcome shouldBe Outcome.Done

        driver.isTapped(grove) shouldBe true
        driver.getLifeTotal(opponent) shouldBe 21
        driver.getLifeTotal(me) shouldBe 20
    }
})

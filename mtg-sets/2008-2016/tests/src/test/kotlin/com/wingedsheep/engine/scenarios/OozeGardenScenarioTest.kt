package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ala.cards.OozeGarden
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Ooze Garden
 * {1}{G}
 * Enchantment
 * {1}{G}, Sacrifice a non-Ooze creature: Create an X/X green Ooze creature token, where X is the
 * sacrificed creature's power. Activate only as a sorcery.
 *
 * X is a cost-linked amount: the sacrificed creature's power as it last existed on the battlefield.
 */
class OozeGardenScenarioTest : FunSpec({

    val abilityId = OozeGarden.activatedAbilities.first().id

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(OozeGarden)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), startingLife = 20)
        return driver
    }

    test("sacrificing a 3/3 creates a 3/3 green Ooze token, and the Ooze can't feed the Garden") {
        val driver = createDriver()
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val garden = driver.putPermanentOnBattlefield(me, "Ooze Garden")
        val courser = driver.putCreatureOnBattlefield(me, "Centaur Courser")

        driver.giveMana(me, Color.GREEN, 2)
        val result = driver.submit(
            ActivateAbility(
                playerId = me,
                sourceId = garden,
                abilityId = abilityId,
                costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(courser)),
            )
        )
        result.outcome shouldBe Outcome.Done
        driver.bothPass()

        driver.findPermanent(me, "Centaur Courser") shouldBe null
        val creatures = driver.getCreatures(me)
        creatures shouldHaveSize 1
        val ooze = creatures.single()
        val projected = driver.state.projectedState
        projected.getPower(ooze) shouldBe 3
        projected.getToughness(ooze) shouldBe 3
        projected.hasSubtype(ooze, "Ooze") shouldBe true
        projected.getColors(ooze) shouldBe setOf(Color.GREEN.name)

        // The token is an Ooze, so it can't pay the "non-Ooze creature" cost.
        driver.giveMana(me, Color.GREEN, 2)
        val second = driver.submit(
            ActivateAbility(
                playerId = me,
                sourceId = garden,
                abilityId = abilityId,
                costPayment = AdditionalCostPayment(sacrificedPermanents = listOf(ooze)),
            )
        )
        second.outcome shouldNotBe Outcome.Done
    }
})

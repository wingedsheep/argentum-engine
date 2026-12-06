package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.wwk.cards.RoilingTerrain
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Roiling Terrain — {2}{R}{R} Sorcery.
 *   "Destroy target land, then Roiling Terrain deals damage to that land's controller equal to the
 *    number of land cards in that player's graveyard."
 *
 * The count is taken after the destruction, so the destroyed land itself is counted, and it reads
 * the land controller's graveyard — not the caster's.
 */
class RoilingTerrainScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(RoilingTerrain)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun castRoilingTerrain(driver: GameTestDriver, player: EntityId, land: EntityId) {
        val spell = driver.putCardInHand(player, "Roiling Terrain")
        driver.giveMana(player, Color.RED, 4)
        driver.submit(
            CastSpell(
                player, spell,
                targets = listOf(ChosenTarget.Permanent(land)),
                paymentStrategy = PaymentStrategy.FromPool
            )
        ).outcome shouldBe Outcome.Done
        driver.bothPass()
    }

    test("damage counts the destroyed land among the land cards in its controller's graveyard") {
        val driver = createDriver()
        val player = driver.activePlayer!!
        val opponent = driver.state.turnOrder.first { it != player }

        driver.putCardInGraveyard(opponent, "Forest")
        driver.putCardInGraveyard(opponent, "Island")
        driver.putCardInGraveyard(opponent, "Centaur Courser")
        val land = driver.putLandOnBattlefield(opponent, "Forest")

        castRoilingTerrain(driver, player, land)

        driver.state.getBattlefield().contains(land) shouldBe false
        driver.state.getZone(ZoneKey(opponent, Zone.GRAVEYARD)).contains(land) shouldBe true
        // Two land cards already there plus the destroyed Forest; Centaur Courser isn't a land.
        driver.getLifeTotal(opponent) shouldBe 17
        driver.getLifeTotal(player) shouldBe 20
    }

    test("land cards in the caster's own graveyard don't count") {
        val driver = createDriver()
        val player = driver.activePlayer!!
        val opponent = driver.state.turnOrder.first { it != player }

        driver.putCardInGraveyard(player, "Forest")
        driver.putCardInGraveyard(player, "Island")
        val land = driver.putLandOnBattlefield(opponent, "Forest")

        castRoilingTerrain(driver, player, land)

        driver.getLifeTotal(opponent) shouldBe 19
        driver.getLifeTotal(player) shouldBe 20
    }
})

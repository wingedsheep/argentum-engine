package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.FreshMeat
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Fresh Meat (NPH #109): "Create a 3/3 green Beast creature token for each creature put into your
 * graveyard from the battlefield this turn."
 *
 * Rulings (2011-06-01): tokens put into your graveyard count, and a card goes to its owner's
 * graveyard — so a creature you own counts whoever controlled it, and one you only controlled doesn't.
 */
class FreshMeatScenarioTest : FunSpec({

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + FreshMeat)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = driver.activePlayer!!
        return Triple(driver, me, driver.getOpponent(me))
    }

    fun GameTestDriver.bolt(caster: EntityId, target: EntityId) {
        val bolt = putCardInHand(caster, "Lightning Bolt")
        giveMana(caster, Color.RED, 1)
        castSpell(caster, bolt, listOf(target))
        bothPass()
    }

    fun GameTestDriver.castFreshMeat(caster: EntityId) {
        val meat = putCardInHand(caster, "Fresh Meat")
        giveMana(caster, Color.GREEN, 4)
        castSpell(caster, meat)
        bothPass()
    }

    test("no creature died this turn: no Beasts") {
        val (driver, me, _) = setup()
        driver.castFreshMeat(me)
        driver.getCreatures(me).size shouldBe 0
    }

    test("counts each creature you own put into your graveyard, tokens included, whoever controlled it") {
        val (driver, me, opponent) = setup()

        // One of mine dies under my control.
        val mine = driver.putCreatureOnBattlefield(me, "Grizzly Bears")
        driver.bolt(me, mine)
        driver.castFreshMeat(me)
        val beasts = driver.getCreatures(me)
        beasts.size shouldBe 1

        // My Beast token dies: a token is put into its owner's graveyard before it ceases to exist.
        driver.bolt(me, beasts.single())

        // A creature of mine the opponent controls dies: it goes to my graveyard.
        val stolenFromMe = driver.putCreatureOnBattlefield(me, "Grizzly Bears")
        driver.addComponent(stolenFromMe, ControllerComponent(opponent))
        driver.bolt(me, stolenFromMe)

        // A creature of the opponent's I control dies: it goes to their graveyard, not mine.
        val stolenByMe = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        driver.addComponent(stolenByMe, ControllerComponent(me))
        driver.bolt(me, stolenByMe)

        driver.getCreatures(me).size shouldBe 0
        driver.castFreshMeat(me)
        driver.getCreatures(me).size shouldBe 3
    }
})

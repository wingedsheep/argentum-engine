package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.bfz.cards.ZulaportCutthroat
import com.wingedsheep.mtg.sets.definitions.dst.cards.DarksteelIngot
import com.wingedsheep.mtg.sets.definitions.lea.cards.DeathWard
import com.wingedsheep.mtg.sets.definitions.lea.cards.RodOfRuin
import com.wingedsheep.mtg.sets.definitions.som.cards.WithstandDeath
import com.wingedsheep.mtg.sets.definitions.tsp.cards.MagusOfTheDisk
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * Magus of the Disk (TSP #27): "This creature enters tapped. {1}, {T}: Destroy all artifacts,
 * creatures, and enchantments."
 */
class MagusOfTheDiskScenarioTest : FunSpec({

    val wipeId = MagusOfTheDisk.activatedAbilities.single().id

    fun setup(): Pair<GameTestDriver, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(
            TestCards.all +
                listOf(MagusOfTheDisk, RodOfRuin, DarksteelIngot, DeathWard, WithstandDeath, ZulaportCutthroat)
        )
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver to me
    }

    fun GameTestDriver.readyMagus(me: EntityId): EntityId =
        putCreatureOnBattlefield(me, "Magus of the Disk").also { removeSummoningSickness(it) }

    fun GameTestDriver.activateWipe(me: EntityId, magus: EntityId) {
        giveColorlessMana(me, 1)
        submitSuccess(ActivateAbility(me, magus, wipeId))
    }

    test("it enters tapped, so it can't be activated even once it is free of summoning sickness") {
        val (driver, me) = setup()
        val card = driver.putCardInHand(me, "Magus of the Disk")
        driver.giveMana(me, Color.WHITE, 4)
        driver.castSpell(me, card).error shouldBe null
        driver.bothPass()

        val magus = driver.findPermanent(me, "Magus of the Disk")!!
        driver.isTapped(magus) shouldBe true
        driver.removeSummoningSickness(magus)
        driver.giveColorlessMana(me, 1)
        driver.submitExpectFailure(ActivateAbility(me, magus, wipeId))
    }

    test("an untapped but summoning-sick Magus can't be activated") {
        val (driver, me) = setup()
        val magus = driver.putCreatureOnBattlefield(me, "Magus of the Disk")
        driver.giveColorlessMana(me, 1)
        driver.submitExpectFailure(ActivateAbility(me, magus, wipeId))
    }

    test("it destroys both players' artifacts, creatures and enchantments and itself, but not lands or indestructibles") {
        val (driver, me) = setup()
        val opponent = driver.getOpponent(me)
        val magus = driver.readyMagus(me)
        driver.putPermanentOnBattlefield(me, "Rod of Ruin")
        driver.putLandOnBattlefield(me, "Plains")
        driver.putCreatureOnBattlefield(opponent, "Centaur Courser")
        driver.putPermanentOnBattlefield(opponent, "Test Enchantment")
        driver.putPermanentOnBattlefield(opponent, "Darksteel Ingot")

        driver.activateWipe(me, magus)
        driver.bothPass()

        driver.getGraveyardCardNames(me) shouldContainExactlyInAnyOrder listOf("Magus of the Disk", "Rod of Ruin")
        driver.getGraveyardCardNames(opponent) shouldContainExactlyInAnyOrder
            listOf("Centaur Courser", "Test Enchantment")
        driver.getPermanents(me).map { driver.getCardName(it) } shouldBe listOf("Plains")
        driver.getPermanents(opponent).map { driver.getCardName(it) } shouldBe listOf("Darksteel Ingot")
    }

    listOf("Death Ward" to Color.WHITE, "Withstand Death" to Color.GREEN).forEach { (instant, color) ->
        test("$instant cast on the Magus in response saves it from its own ability") {
            val (driver, me) = setup()
            val opponent = driver.getOpponent(me)
            val magus = driver.readyMagus(me)
            driver.putCreatureOnBattlefield(opponent, "Centaur Courser")

            driver.activateWipe(me, magus)
            val response = driver.putCardInHand(me, instant)
            driver.giveMana(me, color, 1)
            driver.castSpell(me, response, listOf(magus)).error shouldBe null
            driver.bothPass()
            driver.bothPass()

            driver.state.stack.size shouldBe 0
            driver.findPermanent(me, "Magus of the Disk") shouldBe magus
            driver.getGraveyardCardNames(opponent) shouldBe listOf("Centaur Courser")
        }
    }

    test("everything is destroyed at once, so a dying Zulaport Cutthroat sees every other creature die") {
        val (driver, me) = setup()
        val opponent = driver.getOpponent(me)
        // First onto the battlefield: a one-by-one wipe would destroy it before the others.
        driver.putCreatureOnBattlefield(me, "Zulaport Cutthroat")
        driver.putCreatureOnBattlefield(me, "Centaur Courser")
        val magus = driver.readyMagus(me)

        driver.activateWipe(me, magus)
        driver.bothPass()
        var guard = 0
        while (driver.state.stack.isNotEmpty() && guard++ < 10) driver.bothPass()

        withClue("one trigger each for the Cutthroat, the Courser and the Magus") {
            driver.getLifeTotal(opponent) shouldBe 17
            driver.getLifeTotal(me) shouldBe 23
        }
    }
})

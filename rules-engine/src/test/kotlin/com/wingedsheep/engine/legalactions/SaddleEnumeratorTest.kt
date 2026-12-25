package com.wingedsheep.engine.legalactions

import com.wingedsheep.engine.legalactions.support.EnumerationTestDriver
import com.wingedsheep.engine.state.components.battlefield.SaddledComponent
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CanAttackAsThoughHasty
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.CrewSaddleContribution
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

/**
 * Tests for [enumerators.SaddleEnumerator] (CR 702.171a) using an inline Mount with Saddle 2.
 *
 * Saddle reuses the Crew "tap creatures with total power N" selection, but adds the
 * sorcery-speed restriction and excludes the Mount itself from the eligible creatures.
 */
class SaddleEnumeratorTest : FunSpec({

    val testMount = card("Test Mount") {
        manaCost = "{2}"
        typeLine = "Creature — Mount"
        power = 1
        toughness = 4
        oracleText = "Saddle 2"
        keywordAbility(KeywordAbility.saddle(2))
        triggeredAbility {
            trigger = Triggers.self.attacks()
            triggerRestriction = Conditions.SourceIsSaddled
            effect = Effects.DrawCards(1)
        }
    }

    val testPony = card("Test Pony") {
        manaCost = "{1}"
        typeLine = "Creature — Horse"
        power = 1
        toughness = 1
        oracleText = ""
    }

    // "Saddles Mounts and crews Vehicles as though its power were 2 greater" — the measure the
    // handler charges against, which must be what the enumerator reports.
    val testPilot = card("Test Pilot") {
        manaCost = "{1}"
        typeLine = "Creature — Human Pilot"
        power = 1
        toughness = 1
        oracleText = "This creature saddles Mounts and crews Vehicles as though its power were 2 greater."
        staticAbility { ability = CrewSaddleContribution(modifier = 2) }
    }

    val testWall = card("Test Wall") {
        manaCost = "{1}"
        typeLine = "Creature — Wall"
        power = 3
        toughness = 3
        oracleText = "Defender"
        keywords(Keyword.DEFENDER)
    }

    fun driverInMainPhase(): EnumerationTestDriver {
        val driver = EnumerationTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCards(listOf(testMount, testPony, testPilot, testWall))
        driver.game.initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true)
        driver.game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun EnumerationTestDriver.saddleActionsFor(playerId: EntityId) =
        enumerateFor(playerId).filter { it.actionType == "SaddleMount" }

    test("a Mount with Saddle surfaces a SaddleMount action at sorcery speed") {
        val driver = driverInMainPhase()
        driver.game.putCreatureOnBattlefield(driver.player1, "Test Mount")
        driver.game.putCreatureOnBattlefield(driver.player1, "Grizzly Bears") // 2/2

        val saddleActions = driver.saddleActionsFor(driver.player1)

        saddleActions shouldHaveSize 1
        val saddle = saddleActions.single()
        saddle.tapForPower shouldBe true
        saddle.tapForPowerRequired shouldBe 2
        saddle.affordable shouldBe true // Grizzly Bears' 2 power meets Saddle 2
    }

    test("Saddle 2 is unaffordable when only a single power-1 creature is available") {
        val driver = driverInMainPhase()
        driver.game.putCreatureOnBattlefield(driver.player1, "Test Mount")
        driver.game.putCreatureOnBattlefield(driver.player1, "Test Pony") // 1/1

        val saddle = driver.saddleActionsFor(driver.player1).single()
        saddle.tapForPowerRequired shouldBe 2
        saddle.tapForPowerCreatures!!.sumOf { it.power } shouldBe 1
        saddle.affordable shouldBe false
    }

    test("two power-1 creatures together can afford Saddle 2") {
        val driver = driverInMainPhase()
        driver.game.putCreatureOnBattlefield(driver.player1, "Test Mount")
        driver.game.putCreatureOnBattlefield(driver.player1, "Test Pony")
        driver.game.putCreatureOnBattlefield(driver.player1, "Test Pony")

        val saddle = driver.saddleActionsFor(driver.player1).single()
        saddle.tapForPowerCreatures!! shouldHaveSize 2
        saddle.affordable shouldBe true
    }

    test("the Mount itself is excluded from its own eligible saddle creatures") {
        val driver = driverInMainPhase()
        val mountId = driver.game.putCreatureOnBattlefield(driver.player1, "Test Mount")
        driver.game.putCreatureOnBattlefield(driver.player1, "Grizzly Bears")

        val saddle = driver.saddleActionsFor(driver.player1).single()
        saddle.tapForPowerCreatures!!.map { it.entityId }.contains(mountId) shouldBe false
    }

    test("tapped creatures are not eligible to saddle") {
        val driver = driverInMainPhase()
        driver.game.putCreatureOnBattlefield(driver.player1, "Test Mount")
        val bear = driver.game.putCreatureOnBattlefield(driver.player1, "Grizzly Bears")
        driver.game.tapPermanent(bear)

        val saddle = driver.saddleActionsFor(driver.player1).single()
        saddle.tapForPowerCreatures!!.map { it.entityId }.contains(bear) shouldBe false
        saddle.affordable shouldBe false // no untapped creature left to reach power 2
    }

    // -----------------------------------------------------------------------------------------
    // What the client needs to present the cost: the contribution actually charged, and whether
    // spending a creature on it costs its controller an attacker.
    // -----------------------------------------------------------------------------------------

    test("a candidate's reported power is its crew/saddle contribution, not its printed power") {
        val driver = driverInMainPhase()
        driver.game.putCreatureOnBattlefield(driver.player1, "Test Mount")
        driver.game.putCreatureOnBattlefield(driver.player1, "Test Pilot") // 1/1, contributes 3

        val saddle = driver.saddleActionsFor(driver.player1).single()
        saddle.tapForPowerCreatures!!.single().power shouldBe 3
        // The handler measures the same way, so a lone Pilot must read as affording Saddle 2.
        saddle.affordable shouldBe true
    }

    test("a summoning-sick creature reports canAttack = false; removing the sickness flips it") {
        val driver = driverInMainPhase()
        driver.game.putCreatureOnBattlefield(driver.player1, "Test Mount")
        val bear = driver.game.putCreatureOnBattlefield(driver.player1, "Grizzly Bears")

        driver.saddleActionsFor(driver.player1).single()
            .tapForPowerCreatures!!.single { it.entityId == bear }.canAttack shouldBe false

        driver.game.removeSummoningSickness(bear)

        driver.saddleActionsFor(driver.player1).single()
            .tapForPowerCreatures!!.single { it.entityId == bear }.canAttack shouldBe true
    }

    test("a creature with defender reports canAttack = false even without summoning sickness") {
        val driver = driverInMainPhase()
        driver.game.putCreatureOnBattlefield(driver.player1, "Test Mount")
        val wall = driver.game.putCreatureOnBattlefield(driver.player1, "Test Wall")
        driver.game.removeSummoningSickness(wall)

        val saddle = driver.saddleActionsFor(driver.player1).single()
        saddle.tapForPowerCreatures!!.single { it.entityId == wall }.canAttack shouldBe false
        // It still saddles — saddling is not attacking (CR 702.171a).
        saddle.affordable shouldBe true
    }

    test("a new creature with permission to attack opponents still needs a legal defender") {
        val sprinter = card("Test Sprinter") {
            manaCost = "{2}"
            typeLine = "Creature — Horse"
            power = 2
            toughness = 2
            oracleText = "This creature can attack your opponents as though it had haste."
            staticAbility { ability = CanAttackAsThoughHasty(defendingPlayers = Player.EachOpponent) }
        }
        val guard = card("Test Guard") {
            manaCost = "{3}"
            typeLine = "Creature — Soldier"
            power = 2
            toughness = 2
            oracleText = "Creatures can't attack you."
            staticAbility { ability = CantAttackYou(GroupFilter.AllCreatures) }
        }
        val driver = driverInMainPhase()
        driver.registerCards(listOf(sprinter, guard))
        driver.game.putCreatureOnBattlefield(driver.player1, "Test Mount")
        driver.game.putCreatureOnBattlefield(driver.player1, sprinter.name)
        driver.saddleActionsFor(driver.player1).single().tapForPowerCreatures!!.single().canAttack shouldBe true

        driver.game.putCreatureOnBattlefield(driver.player2, guard.name)
        val saddle = driver.saddleActionsFor(driver.player1).single()
        saddle.tapForPowerCreatures!!.single().canAttack shouldBe false
        saddle.affordable shouldBe true
    }

    test("the action is labelled 'again' on a Mount that is already saddled") {
        val driver = driverInMainPhase()
        val mount = driver.game.putCreatureOnBattlefield(driver.player1, "Test Mount")
        driver.game.putCreatureOnBattlefield(driver.player1, "Grizzly Bears")

        driver.saddleActionsFor(driver.player1).single().description shouldBe "Saddle Test Mount"

        // Saddle has no once-each-turn clause (CR 702.171a), so it stays offered — the label is
        // what stops a player spending creatures on a designation they already have.
        driver.game.addComponent(mount, SaddledComponent)

        driver.saddleActionsFor(driver.player1).single().description shouldBe
            "Saddle Test Mount again"
    }

    test("Saddle is NOT available to a player who isn't the active player (sorcery-speed gate)") {
        val driver = driverInMainPhase()
        // Mount controlled by player2 while it is player1's main phase.
        driver.game.putCreatureOnBattlefield(driver.player2, "Test Mount")
        driver.game.putCreatureOnBattlefield(driver.player2, "Grizzly Bears")

        driver.saddleActionsFor(driver.player2).shouldBeEmpty()
    }
})

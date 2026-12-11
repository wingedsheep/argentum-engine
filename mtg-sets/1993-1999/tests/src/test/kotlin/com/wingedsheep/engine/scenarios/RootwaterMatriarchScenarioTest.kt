package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.lea.cards.Disenchant
import com.wingedsheep.mtg.sets.definitions.mir.cards.Pacifism
import com.wingedsheep.mtg.sets.definitions.tmp.cards.RootwaterMatriarch
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Rootwater Matriarch (Tempest) — "{T}: Gain control of target creature for as long as that
 * creature is enchanted." Exercises `Duration.WhileAffectedEnchanted` through real Aura casts and
 * removal (CR 611.2b): no steal when the creature isn't enchanted as the ability resolves, the
 * steal ends when its last Aura leaves, and a later Aura doesn't restart it.
 */
class RootwaterMatriarchScenarioTest : FunSpec({

    val abilityId = RootwaterMatriarch.activatedAbilities.first().id

    class Board(val driver: GameTestDriver, val alice: EntityId, val bob: EntityId, val matriarch: EntityId, val bear: EntityId)

    fun setup(): Board {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.registerCard(RootwaterMatriarch)
        driver.registerCard(Pacifism)
        driver.registerCard(Disenchant)
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40), startingLife = 20)
        val alice = driver.activePlayer!!
        val bob = driver.getOpponent(alice)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        repeat(6) { driver.putLandOnBattlefield(alice, "Plains") }
        val matriarch = driver.putCreatureOnBattlefield(alice, "Rootwater Matriarch")
        driver.removeSummoningSickness(matriarch)
        val bear = driver.putCreatureOnBattlefield(bob, "Grizzly Bears")
        return Board(driver, alice, bob, matriarch, bear)
    }

    fun Board.enchantBear(): EntityId {
        val aura = driver.putCardInHand(alice, "Pacifism")
        driver.castSpell(alice, aura, listOf(bear)).error shouldBe null
        driver.bothPass()
        return aura
    }

    fun Board.disenchant(aura: EntityId) {
        val spell = driver.putCardInHand(alice, "Disenchant")
        driver.castSpell(alice, spell, listOf(aura)).error shouldBe null
        driver.bothPass()
    }

    fun Board.activate() {
        driver.submitSuccess(
            ActivateAbility(
                playerId = alice,
                sourceId = matriarch,
                abilityId = abilityId,
                targets = listOf(ChosenTarget.Permanent(bear))
            )
        )
        driver.bothPass()
    }

    fun Board.controllerOfBear() = driver.state.projectedState.getController(bear)

    test("steals an enchanted creature") {
        val board = setup()
        board.enchantBear()
        board.activate()
        board.controllerOfBear() shouldBe board.alice
    }

    test("an unenchanted creature is a legal target, but nothing happens") {
        val board = setup()
        board.activate()
        withClue("the duration had already ended before the effect began") {
            board.controllerOfBear() shouldBe board.bob
        }
        board.driver.state.floatingEffects.size shouldBe 0
    }

    test("control returns when the creature stops being enchanted, and a new Aura doesn't restart it") {
        val board = setup()
        val aura = board.enchantBear()
        board.activate()
        board.controllerOfBear() shouldBe board.alice

        board.disenchant(aura)
        withClue("the last Aura left, so the steal ends") {
            board.controllerOfBear() shouldBe board.bob
        }

        board.enchantBear()
        withClue("CR 611.2b: a 'for as long as' effect that ended doesn't come back") {
            board.controllerOfBear() shouldBe board.bob
        }
    }

    test("the steal outlives the Matriarch leaving the battlefield") {
        val board = setup()
        board.enchantBear()
        board.activate()
        board.driver.moveToGraveyard(board.matriarch)
        board.controllerOfBear() shouldBe board.alice
    }
})

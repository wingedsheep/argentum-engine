package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseColorDecision
import com.wingedsheep.engine.core.ColorChosenResponse
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.lea.cards.Thoughtlace
import com.wingedsheep.mtg.sets.definitions.tsp.cards.MomentaryBlink
import com.wingedsheep.mtg.sets.definitions.tsp.cards.Moonlace
import com.wingedsheep.mtg.sets.definitions.tsp.cards.PentarchPaladin
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Pentarch Paladin (TSP #32): "As this creature enters, choose a color. {W}{W}, {T}: Destroy target
 * permanent of the chosen color."
 *
 * Covers which permanents are legal targets, the color check on resolution, and the chosen color
 * surviving a Paladin that leaves the battlefield in response.
 */
class PentarchPaladinScenarioTest : FunSpec({

    class Board(val driver: GameTestDriver, val me: EntityId) {
        val opponent = driver.getOpponent(me)
        var paladin: EntityId = me // set by castPaladin

        fun answerColor(color: Color) {
            val decision = driver.pendingDecision
            decision.shouldBeInstanceOf<ChooseColorDecision>()
            driver.submitDecision(me, ColorChosenResponse(decision.id, color))
        }

        fun castPaladin(color: Color) {
            val card = driver.putCardInHand(me, "Pentarch Paladin")
            driver.giveMana(me, Color.WHITE, 5)
            driver.castSpell(me, card).error shouldBe null
            driver.bothPass()
            answerColor(color)
            paladin = driver.findPermanent(me, "Pentarch Paladin") ?: error("Pentarch Paladin did not resolve")
            driver.removeSummoningSickness(paladin)
        }

        fun legalTargets(): List<EntityId> {
            driver.giveMana(me, Color.WHITE, 2)
            return driver.legalActions(me)
                .filter { (it.action as? ActivateAbility)?.sourceId == paladin }
                .flatMap { it.validTargets.orEmpty() }
        }

        fun activation(target: EntityId) = ActivateAbility(
            me, paladin, PentarchPaladin.activatedAbilities.single().id,
            targets = listOf(ChosenTarget.Permanent(target)),
        )

        fun activateOn(target: EntityId) {
            driver.giveMana(me, Color.WHITE, 2)
            driver.submitSuccess(activation(target))
        }

        /** Cast [name] at [target] with [mana] and resolve only that spell. */
        fun castAndResolve(name: String, target: EntityId, mana: Color, amount: Int = 1) {
            val card = driver.putCardInHand(me, name)
            driver.giveMana(me, mana, amount)
            driver.castSpell(me, card, listOf(target)).error shouldBe null
            driver.bothPass()
        }
    }

    fun setup(): Board {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(PentarchPaladin, Moonlace, Thoughtlace, MomentaryBlink))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return Board(driver, me)
    }

    test("targets any permanent that has the chosen color, multicolored ones included, never a colorless one") {
        val board = setup()
        val driver = board.driver
        board.castPaladin(Color.GREEN)
        val green = driver.putCreatureOnBattlefield(board.opponent, "Centaur Courser")
        val greenWhite = driver.putCreatureOnBattlefield(board.opponent, "Safehold Elite")
        val myGreen = driver.putCreatureOnBattlefield(board.me, "Llanowar Elves")
        val white = driver.putCreatureOnBattlefield(board.opponent, "Savannah Lions")
        val colorless = driver.putCreatureOnBattlefield(board.opponent, "Artifact Creature")
        val land = driver.putPermanentOnBattlefield(board.opponent, "Plains")

        board.legalTargets() shouldContainExactlyInAnyOrder listOf(green, greenWhite, myGreen)
        listOf(white, colorless, land).forEach { driver.submitExpectFailure(board.activation(it)) }

        driver.submitSuccess(board.activation(green))
        driver.isTapped(board.paladin) shouldBe true
        driver.bothPass()
        driver.getGraveyardCardNames(board.opponent) shouldBe listOf("Centaur Courser")
    }

    test("reads the permanent's current color, not its printed one") {
        val board = setup()
        board.castPaladin(Color.BLUE)
        val courser = board.driver.putCreatureOnBattlefield(board.opponent, "Centaur Courser")
        board.legalTargets() shouldBe emptyList()

        board.castAndResolve("Thoughtlace", courser, Color.BLUE)
        board.legalTargets() shouldBe listOf(courser)
    }

    test("a target that loses the chosen color in response is not destroyed") {
        val board = setup()
        board.castPaladin(Color.GREEN)
        val courser = board.driver.putCreatureOnBattlefield(board.opponent, "Centaur Courser")
        board.activateOn(courser)
        board.castAndResolve("Moonlace", courser, Color.BLUE)
        board.driver.bothPass()

        board.driver.state.stack.size shouldBe 0
        board.driver.findPermanent(board.opponent, "Centaur Courser") shouldBe courser
    }

    test("the chosen color is still known after the Paladin dies in response") {
        val board = setup()
        board.castPaladin(Color.GREEN)
        val courser = board.driver.putCreatureOnBattlefield(board.opponent, "Centaur Courser")
        board.activateOn(courser)
        board.castAndResolve("Lightning Bolt", board.paladin, Color.RED)
        board.driver.findPermanent(board.me, "Pentarch Paladin") shouldBe null
        board.driver.bothPass()

        board.driver.getGraveyardCardNames(board.opponent) shouldBe listOf("Centaur Courser")
    }

    test("a Paladin blinked in response chooses anew without changing the ability on the stack") {
        val board = setup()
        board.castPaladin(Color.GREEN)
        val courser = board.driver.putCreatureOnBattlefield(board.opponent, "Centaur Courser")
        val lions = board.driver.putCreatureOnBattlefield(board.opponent, "Savannah Lions")
        board.activateOn(courser)
        board.castAndResolve("Momentary Blink", board.paladin, Color.WHITE, amount = 2)
        board.answerColor(Color.WHITE)
        withClue("only the first Paladin's ability is left on the stack") {
            board.driver.state.stack.size shouldBe 1
        }
        board.driver.bothPass()
        board.driver.getGraveyardCardNames(board.opponent) shouldBe listOf("Centaur Courser")

        board.paladin = board.driver.findPermanent(board.me, "Pentarch Paladin") ?: error("Paladin did not return")
        board.driver.removeSummoningSickness(board.paladin)
        withClue("the returned Paladin uses its new choice") {
            board.legalTargets() shouldContainExactlyInAnyOrder listOf(board.paladin, lions)
        }
    }
})

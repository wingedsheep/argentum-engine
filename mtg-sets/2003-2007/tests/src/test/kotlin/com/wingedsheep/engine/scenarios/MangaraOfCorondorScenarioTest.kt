package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.MangaraOfCorondor
import com.wingedsheep.mtg.sets.definitions.tsp.cards.MomentaryBlink
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Mangara of Corondor (TSP #28): "{T}: Exile Mangara and target permanent."
 *
 * Covers both rulings: an illegal target leaves Mangara alone, and a Mangara that has left the
 * battlefield (even one that already came back) is not exiled while the target still is.
 */
class MangaraOfCorondorScenarioTest : FunSpec({

    class Board(val driver: GameTestDriver, val me: EntityId, val mangara: EntityId, val courser: EntityId) {
        val opponent = driver.getOpponent(me)

        fun activateOn(target: EntityId) {
            driver.submitSuccess(
                ActivateAbility(
                    me, mangara, MangaraOfCorondor.activatedAbilities.single().id,
                    targets = listOf(ChosenTarget.Permanent(target)),
                )
            )
        }

        fun respondWithBolt(target: EntityId) {
            val bolt = driver.putCardInHand(me, "Lightning Bolt")
            driver.giveMana(me, Color.RED, 1)
            driver.castSpell(me, bolt, listOf(target)).error shouldBe null
            driver.bothPass()
        }
    }

    fun setup(): Board {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(MangaraOfCorondor, MomentaryBlink))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val mangara = driver.putCreatureOnBattlefield(me, "Mangara of Corondor")
        driver.removeSummoningSickness(mangara)
        val courser = driver.putCreatureOnBattlefield(driver.getOpponent(me), "Centaur Courser")
        return Board(driver, me, mangara, courser)
    }

    test("exiles Mangara and the target, each to its owner's exile") {
        val board = setup()
        board.activateOn(board.courser)
        withClue("exiling Mangara is part of the effect, not a cost") {
            board.driver.findPermanent(board.me, "Mangara of Corondor") shouldBe board.mangara
        }
        board.driver.bothPass()

        board.driver.getExileCardNames(board.me) shouldBe listOf("Mangara of Corondor")
        board.driver.getExileCardNames(board.opponent) shouldBe listOf("Centaur Courser")
    }

    test("an illegal target means Mangara isn't exiled either") {
        val board = setup()
        board.activateOn(board.courser)
        board.respondWithBolt(board.courser)
        board.driver.bothPass()

        board.driver.state.stack.size shouldBe 0
        board.driver.findPermanent(board.me, "Mangara of Corondor") shouldBe board.mangara
        board.driver.getExileCardNames(board.me) shouldBe emptyList()
        board.driver.getGraveyardCardNames(board.opponent) shouldBe listOf("Centaur Courser")
    }

    test("a Mangara that died in response stays in the graveyard and the target is still exiled") {
        val board = setup()
        board.activateOn(board.courser)
        board.respondWithBolt(board.mangara)
        board.driver.bothPass()

        board.driver.getExileCardNames(board.opponent) shouldBe listOf("Centaur Courser")
        board.driver.getExileCardNames(board.me) shouldBe emptyList()
        (board.mangara in board.driver.getGraveyard(board.me)) shouldBe true
    }

    test("a Mangara blinked in response is a new object and stays on the battlefield") {
        val board = setup()
        board.activateOn(board.courser)
        val blink = board.driver.putCardInHand(board.me, "Momentary Blink")
        board.driver.giveMana(board.me, Color.WHITE, 2)
        board.driver.castSpell(board.me, blink, listOf(board.mangara)).error shouldBe null
        board.driver.bothPass()
        withClue("only Mangara's ability is left on the stack") {
            board.driver.state.stack.size shouldBe 1
        }
        board.driver.bothPass()

        board.driver.getExileCardNames(board.opponent) shouldBe listOf("Centaur Courser")
        withClue("the returned Mangara is not the one the ability exiles") {
            (board.driver.findPermanent(board.me, "Mangara of Corondor") != null) shouldBe true
            board.driver.getExileCardNames(board.me) shouldBe emptyList()
        }
    }

    test("Mangara can target itself and is exiled once") {
        val board = setup()
        board.activateOn(board.mangara)
        board.driver.bothPass()

        board.driver.getExileCardNames(board.me) shouldBe listOf("Mangara of Corondor")
        board.driver.findPermanent(board.opponent, "Centaur Courser") shouldBe board.courser
    }
})

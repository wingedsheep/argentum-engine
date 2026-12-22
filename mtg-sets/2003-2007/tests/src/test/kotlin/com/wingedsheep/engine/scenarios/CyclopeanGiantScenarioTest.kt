package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.atq.cards.StripMine
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Cyclopean Giant (TSP #100): "When this creature dies, target land becomes a Swamp. Exile this
 * card."
 *
 * The two instructions share one targeted ability: both happen, or (illegal target) neither does.
 */
class CyclopeanGiantScenarioTest : FunSpec({

    class Board(val driver: GameTestDriver, val me: EntityId, val opponent: EntityId, val village: EntityId, val mine: EntityId) {
        /** Bolt [creature], then aim the resulting dies trigger at Treetop Village. */
        fun killAndTargetVillage(creature: EntityId) {
            val bolt = driver.putCardInHand(me, "Lightning Bolt")
            driver.giveMana(me, Color.RED, 1)
            driver.castSpell(me, bolt, listOf(creature)).error shouldBe null
            driver.bothPass()
            driver.getGraveyard(me) shouldContain creature
            driver.submitTargetSelection(me, listOf(village)).error shouldBe null
            driver.state.stack.size shouldBe 1
        }
    }

    fun setup(): Board {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.initMirrorMatch(deck = Deck.of("Island" to 40))
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val village = driver.putLandOnBattlefield(opponent, "Treetop Village")
        val mine = driver.putLandOnBattlefield(opponent, "Strip Mine")
        return Board(driver, me, opponent, village, mine)
    }

    test("the land becomes only a Swamp, for good, and the Giant is exiled") {
        val board = setup()
        val driver = board.driver
        val giant = driver.putCreatureOnBattlefield(board.me, "Cyclopean Giant")
        board.killAndTargetVillage(giant)
        driver.bothPass()

        driver.state.projectedState.getSubtypes(board.village) shouldBe setOf("Swamp")
        driver.state.projectedState.hasLostAllAbilities(board.village) shouldBe true
        driver.getExile(board.me) shouldContain giant
        driver.getGraveyard(board.me) shouldNotContain giant

        withClue("the former Treetop Village taps for {B}") {
            val ritual = driver.putCardInHand(board.opponent, "Dark Ritual")
            driver.passPriority(board.me)
            driver.castSpell(board.opponent, ritual).error shouldBe null
            driver.isTapped(board.village) shouldBe true
        }

        driver.passPriorityUntil(Step.UPKEEP, activePlayer = board.opponent)
        withClue("the change does not wear off at end of turn") {
            driver.state.projectedState.getSubtypes(board.village) shouldBe setOf("Swamp")
        }
    }

    test("if the target land is gone, the Giant stays in the graveyard") {
        val board = setup()
        val driver = board.driver
        val giant = driver.putCreatureOnBattlefield(board.me, "Cyclopean Giant")
        board.killAndTargetVillage(giant)

        driver.passPriority(board.me)
        driver.submitSuccess(
            ActivateAbility(
                playerId = board.opponent,
                sourceId = board.mine,
                abilityId = StripMine.activatedAbilities[1].id,
                targets = listOf(ChosenTarget.Permanent(board.village))
            )
        )
        driver.bothPass()
        driver.getGraveyard(board.opponent) shouldContain board.village
        driver.bothPass()

        driver.state.stack.size shouldBe 0
        driver.getGraveyard(board.me) shouldContain giant
        driver.getExile(board.me) shouldNotContain giant
    }

    test("a Giant that left the graveyard in response is not exiled, but the land still changes") {
        val board = setup()
        val driver = board.driver
        val giant = driver.putCreatureOnBattlefield(board.me, "Cyclopean Giant")
        board.killAndTargetVillage(giant)

        val mannequin = driver.putCardInHand(board.me, "Makeshift Mannequin")
        driver.giveMana(board.me, Color.BLACK, 4)
        driver.castSpellWithTargets(
            board.me, mannequin, listOf(ChosenTarget.Card(giant, board.me, Zone.GRAVEYARD))
        ).error shouldBe null
        driver.bothPass()
        driver.getPermanents(board.me) shouldContain giant
        driver.bothPass()

        driver.state.stack.size shouldBe 0
        driver.state.projectedState.getSubtypes(board.village) shouldBe setOf("Swamp")
        driver.getPermanents(board.me) shouldContain giant
    }

    test("a Vesuvan Shapeshifter that died as a copy of the Giant is exiled") {
        val board = setup()
        val driver = board.driver
        val original = driver.putCreatureOnBattlefield(board.opponent, "Cyclopean Giant")
        val shifter = driver.putCardInHand(board.me, "Vesuvan Shapeshifter")
        driver.giveMana(board.me, Color.BLUE, 5)
        driver.castSpell(board.me, shifter).error shouldBe null
        driver.bothPass()
        driver.submitCardSelection(board.me, listOf(original)).error shouldBe null
        driver.getCardName(shifter) shouldBe "Cyclopean Giant"

        board.killAndTargetVillage(shifter)
        driver.getCardName(shifter) shouldBe "Vesuvan Shapeshifter"
        driver.bothPass()

        driver.state.projectedState.getSubtypes(board.village) shouldBe setOf("Swamp")
        driver.getExile(board.me) shouldContain shifter
        driver.getPermanents(board.opponent) shouldContain original
    }
})

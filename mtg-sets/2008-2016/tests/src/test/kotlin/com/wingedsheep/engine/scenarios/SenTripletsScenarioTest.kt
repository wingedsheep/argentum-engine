package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.core.TypecycleCard
import com.wingedsheep.engine.legalactions.utils.HandPlayGrants
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.engine.view.ClientStateTransformer
import com.wingedsheep.mtg.sets.definitions.arb.cards.IgneousPouncer
import com.wingedsheep.mtg.sets.definitions.arb.cards.SenTriplets
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Sen Triplets (ARB) — "At the beginning of your upkeep, choose target opponent. This turn, that
 * player can't cast spells or activate abilities and plays with their hand revealed. You may play
 * lands and cast spells from that player's hand this turn."
 */
class SenTripletsScenarioTest : FunSpec({

    class Game(val driver: GameTestDriver, val you: EntityId, val opponent: EntityId, val triplets: EntityId)

    fun newGame(): Game {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + SenTriplets + IgneousPouncer)
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true, startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val you = driver.activePlayer!!
        val opponent = driver.getOpponent(you)
        val triplets = driver.putCreatureOnBattlefield(you, "Sen Triplets")
        return Game(driver, you, opponent, triplets)
    }

    fun resolveStack(driver: GameTestDriver) {
        var guard = 0
        while (guard++ < 30 && driver.state.stack.isNotEmpty() && driver.state.pendingDecision == null) driver.bothPass()
    }

    /** Advance to your next upkeep, aim the trigger at the opponent and resolve it. */
    fun resolveUpkeepTrigger(game: Game) {
        val driver = game.driver
        driver.passPriorityUntil(Step.UPKEEP, game.you)
        if (driver.state.pendingDecision != null) {
            driver.submitTargetSelection(game.you, listOf(game.opponent)).error shouldBe null
        }
        resolveStack(driver)
    }

    fun playableCardIds(driver: GameTestDriver, playerId: EntityId) =
        driver.legalActions(playerId).mapNotNull {
            when (val action = it.action) {
                is CastSpell -> action.cardId
                is PlayLand -> action.cardId
                else -> null
            }
        }

    fun visibleTo(driver: GameTestDriver, viewer: EntityId, cardId: EntityId, spectator: Boolean = false): Boolean =
        cardId in ClientStateTransformer(driver.cardRegistry, predicateEvaluator = PredicateEvaluator(cardRegistry = null))
            .transform(driver.state, viewingPlayerId = viewer, isSpectator = spectator).cards

    test("you see the opponent's hand and may cast a spell from it with your mana; the permanent is yours") {
        val game = newGame()
        val driver = game.driver
        val courser = driver.putCardInHand(game.opponent, "Centaur Courser") // {2}{G}
        visibleTo(driver, game.you, courser) shouldBe false

        resolveUpkeepTrigger(game)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN, game.you)
        visibleTo(driver, game.you, courser) shouldBe true
        driver.giveMana(game.you, Color.GREEN, 3)
        (courser in playableCardIds(driver, game.you)) shouldBe true

        driver.castSpell(game.you, courser).error shouldBe null
        resolveStack(driver)

        val permanent = driver.findPermanent(game.you, "Centaur Courser")
        (permanent != null) shouldBe true
        driver.getController(permanent!!) shouldBe game.you
        driver.state.getEntity(permanent)?.get<OwnerComponent>()?.playerId shouldBe game.opponent
        (courser in driver.getHand(game.opponent)) shouldBe false
    }

    test("timing still applies: outside your main phase only an instant from their hand is offered") {
        val game = newGame()
        val driver = game.driver
        val courser = driver.putCardInHand(game.opponent, "Centaur Courser")
        val bolt = driver.putCardInHand(game.opponent, "Lightning Bolt")
        resolveUpkeepTrigger(game)
        driver.passPriorityUntil(Step.DRAW, game.you)
        driver.giveMana(game.you, Color.GREEN, 3)
        driver.giveMana(game.you, Color.RED, 1)
        (courser in playableCardIds(driver, game.you)) shouldBe false
        (bolt in playableCardIds(driver, game.you)) shouldBe true
    }

    test("a land from their hand uses your land play, and only one") {
        val game = newGame()
        val driver = game.driver
        val first = driver.putCardInHand(game.opponent, "Swamp")
        val second = driver.putCardInHand(game.opponent, "Swamp")
        resolveUpkeepTrigger(game)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN, game.you)

        (first in playableCardIds(driver, game.you)) shouldBe true
        driver.playLand(game.you, first).error shouldBe null
        driver.getController(first) shouldBe game.you
        driver.state.getEntity(first)?.get<OwnerComponent>()?.playerId shouldBe game.opponent
        (first in driver.getHand(game.opponent)) shouldBe false

        (second in playableCardIds(driver, game.you)) shouldBe false
        driver.submitExpectFailure(PlayLand(game.you, second))
    }

    test("the opponent can't cast spells or activate abilities, mana abilities included") {
        val game = newGame()
        val driver = game.driver
        val swamp = driver.putLandOnBattlefield(game.opponent, "Swamp")
        val bolt = driver.putCardInHand(game.opponent, "Lightning Bolt")
        resolveUpkeepTrigger(game)
        driver.giveMana(game.opponent, Color.RED, 1)
        driver.passPriority(game.you)
        driver.state.priorityPlayerId shouldBe game.opponent

        driver.submitExpectFailure(CastSpell(game.opponent, bolt, targets = listOf(ChosenTarget.Player(game.you))))
        driver.legalActions(game.opponent).any { (it.action as? CastSpell)?.cardId == bolt } shouldBe false
        driver.legalActions(game.opponent).any { (it.action as? ActivateAbility)?.sourceId == swamp } shouldBe false
    }

    test("the ban reaches abilities of cards in the opponent's hand: no typecycling") {
        val game = newGame()
        val driver = game.driver
        val pouncer = driver.putCardInHand(game.opponent, "Igneous Pouncer")
        resolveUpkeepTrigger(game)
        driver.giveMana(game.opponent, Color.BLACK, 2)
        driver.passPriority(game.you)
        driver.state.priorityPlayerId shouldBe game.opponent

        driver.legalActions(game.opponent).any { (it.action as? TypecycleCard)?.cardId == pouncer } shouldBe false
        driver.submitExpectFailure(TypecycleCard(game.opponent, pouncer))
        // Nor may you activate it from their hand: only playing lands and casting spells opens.
        driver.legalActions(game.you).any { (it.action as? TypecycleCard)?.cardId == pouncer } shouldBe false
    }

    test("the opponent's hand is revealed publicly, and only you hold the play permission") {
        val game = newGame()
        val driver = game.driver
        val card = driver.putCardInHand(game.opponent, "Grizzly Bears")
        val yours = driver.putCardInHand(game.you, "Grizzly Bears")
        visibleTo(driver, game.you, card, spectator = true) shouldBe false

        resolveUpkeepTrigger(game)
        // Public: a spectator sees it too — but not your own hand, which is still hidden.
        visibleTo(driver, game.you, card, spectator = true) shouldBe true
        visibleTo(driver, game.opponent, yours, spectator = true) shouldBe false
        HandPlayGrants.openHandOwners(driver.state, game.you) shouldBe listOf(game.opponent)
        HandPlayGrants.openHandOwners(driver.state, game.opponent) shouldBe emptyList()
    }

    test("everything outlasts Sen Triplets and ends with the turn") {
        val game = newGame()
        val driver = game.driver
        val swamp = driver.putLandOnBattlefield(game.opponent, "Swamp")
        val bolt = driver.putCardInHand(game.opponent, "Lightning Bolt")
        resolveUpkeepTrigger(game)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN, game.you)
        driver.moveToGraveyard(game.triplets)

        visibleTo(driver, game.you, bolt) shouldBe true
        driver.giveMana(game.you, Color.RED, 1)
        (bolt in playableCardIds(driver, game.you)) shouldBe true

        // Into the opponent's upkeep: every grant expired at cleanup. An instant would be
        // castable here, so only the permission's end keeps it from you.
        driver.passPriorityUntil(Step.UPKEEP, game.opponent)
        driver.giveMana(game.you, Color.RED, 1)
        visibleTo(driver, game.you, bolt) shouldBe false
        HandPlayGrants.openHandOwners(driver.state, game.you) shouldBe emptyList()
        (bolt in playableCardIds(driver, game.you)) shouldBe false
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN, game.opponent)
        driver.legalActions(game.opponent).any { (it.action as? ActivateAbility)?.sourceId == swamp } shouldBe true
    }
})

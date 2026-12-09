package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantPlayLands
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * `PlayersCantPlayLands.conditionFromCaster` — a land lock whose gate is read from the seat of the
 * player trying to play the land (Ward of Bones: "Each opponent who controls more lands than you
 * can't play lands"). "You" in the condition is the would-be player; `Player.ControllerOfSource`
 * is the lock's controller. Pins both the enumerator and `PlayLandHandler`, the equal-count edge
 * (strictly more), and the default (controller's seat) staying unchanged.
 */
class PlayerRelativeLandLockTest : FunSpec({

    val moreLands = Conditions.CompareAmounts(
        DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land).count(),
        ComparisonOperator.GT,
        DynamicAmounts.battlefield(Player.ControllerOfSource, GameObjectFilter.Land).count(),
    )
    val perPlayerLock = card("Land Census Warden") {
        manaCost = "{2}"
        typeLine = "Artifact"
        oracleText = "Each opponent who controls more lands than you can't play lands."
        staticAbility {
            ability = PlayersCantPlayLands(Player.EachOpponent, condition = moreLands, conditionFromCaster = true)
        }
    }
    val controllerSeatLock = card("Controller Seat Warden") {
        manaCost = "{2}"
        typeLine = "Artifact"
        oracleText = ""
        staticAbility { ability = PlayersCantPlayLands(Player.EachOpponent, condition = moreLands) }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(perPlayerLock, controllerSeatLock))
        initMirrorMatch(Deck.of("Forest" to 40), startingLife = 20, startingPlayer = 1)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.landPlaysFor(playerId: EntityId, cardId: EntityId): List<PlayLand> =
        LegalActionEnumerator.create(cardRegistry)
            .enumerate(state, playerId)
            .mapNotNull { it.action as? PlayLand }
            .filter { it.cardId == cardId }

    fun GameTestDriver.lands(playerId: EntityId, n: Int) = repeat(n) { putPermanentOnBattlefield(playerId, "Forest") }

    test("an opponent who controls more lands than the lock's controller can't play a land") {
        val d = driver()
        d.activePlayer shouldBe d.player2
        d.putPermanentOnBattlefield(d.player1, "Land Census Warden")
        d.lands(d.player1, 2)
        d.lands(d.player2, 3)
        val forest = d.putCardInHand(d.player2, "Forest")

        d.landPlaysFor(d.player2, forest).shouldBeEmpty()
        d.playLand(d.player2, forest).error shouldNotBe null
    }

    test("an opponent with as many lands (not more) plays normally") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Land Census Warden")
        d.lands(d.player1, 3)
        d.lands(d.player2, 3)
        val forest = d.putCardInHand(d.player2, "Forest")

        d.landPlaysFor(d.player2, forest).shouldNotBeEmpty()
        d.playLand(d.player2, forest).error shouldBe null
    }

    test("the lock lifts as soon as the opponent's count drops to the controller's") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Land Census Warden")
        d.lands(d.player1, 3)
        d.lands(d.player2, 4)
        val forest = d.putCardInHand(d.player2, "Forest")
        d.landPlaysFor(d.player2, forest).shouldBeEmpty()

        d.putPermanentOnBattlefield(d.player1, "Forest")
        d.landPlaysFor(d.player2, forest).shouldNotBeEmpty()
    }

    test("without conditionFromCaster the gate reads the controller's seat, so the same condition never bites") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Controller Seat Warden")
        d.lands(d.player1, 1)
        d.lands(d.player2, 5)
        val forest = d.putCardInHand(d.player2, "Forest")

        d.landPlaysFor(d.player2, forest).shouldNotBeEmpty()
    }
})

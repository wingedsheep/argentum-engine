package com.wingedsheep.engine.predicates

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.components.player.CreatureDeathsThisTurnComponent
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.engine.support.creatureDeath
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.Json

/**
 * [DynamicAmount.CreaturesDiedThisTurnMatching] counts the per-death record
 * ([CreatureDeathsThisTurnComponent]) — one entry per creature that died, filed under the controller
 * it died under — matched against the filter like the `CreatureDiedThisTurnMatching` condition.
 * An owner filter reads each record's frozen owner, so "put into your graveyard" (a card goes to its
 * owner's graveyard, CR 404.2) counts a creature of yours that died under an opponent's control.
 */
class CreaturesDiedThisTurnMatchingTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.record(player: EntityId, vararg deaths: EntitySnapshot) =
        replaceState(state.updateEntity(player) { it.with(CreatureDeathsThisTurnComponent(deaths.toList())) })

    fun GameTestDriver.zubera(vararg subtypes: String) =
        creatureDeath(subtypes = setOf("Zubera", "Spirit") + subtypes)

    fun GameTestDriver.died(owner: EntityId, controller: EntityId, token: Boolean = false) =
        creatureDeath().copy(ownerId = owner, controllerId = controller, wasToken = token)

    fun GameTestDriver.eval(amount: DynamicAmount): Int =
        PredicateEvaluator(cardRegistry = null).amounts.evaluate(state, amount, EffectContext(sourceId = null, controllerId = player1))

    val zuberas = GameObjectFilter.Creature.withSubtype("Zubera")
    val yours = GameObjectFilter.Creature.ownedByYou()

    test("zero when nothing has died") {
        driver().eval(DynamicAmounts.creaturesDiedThisTurnMatching(zuberas)) shouldBe 0
    }

    test("game-wide by default: sums every player's matching deaths and skips the rest") {
        val d = driver()
        d.record(d.player1, d.zubera(), creatureDeath(subtypes = setOf("Bear")))
        d.record(d.player2, d.zubera())
        d.eval(DynamicAmounts.creaturesDiedThisTurnMatching(zuberas)) shouldBe 2
    }

    test("a player-scoped count only reads deaths under that player's control") {
        val d = driver()
        d.record(d.player1, d.zubera())
        d.record(d.player2, d.zubera(), d.zubera())
        d.eval(DynamicAmounts.creaturesDiedThisTurnMatching(zuberas, Player.You)) shouldBe 1
        d.eval(DynamicAmounts.creaturesDiedThisTurnMatching(zuberas, Player.EachOpponent)) shouldBe 2
    }

    test("a death carrying the subtype counts once regardless of its other subtypes") {
        val d = driver()
        d.record(d.player1, d.zubera("Warrior"))
        d.eval(DynamicAmounts.creaturesDiedThisTurnMatching(GameObjectFilter.Creature.withSubtype("Spirit"))) shouldBe 1
        d.eval(DynamicAmounts.creaturesDiedThisTurnMatching(zuberas)) shouldBe 1
    }

    test("an owner filter counts by owner across every seat's records, tokens included") {
        val d = driver()
        // Under my control: one of mine, one token of mine, one I had stolen.
        d.record(d.player1, d.died(d.player1, d.player1), d.died(d.player1, d.player1, token = true), d.died(d.player2, d.player1))
        // Under the opponent's control: one of mine they had stolen, one of theirs.
        d.record(d.player2, d.died(d.player1, d.player2), d.died(d.player2, d.player2))
        d.eval(DynamicAmounts.creaturesDiedThisTurnMatching(yours)) shouldBe 3
        d.eval(DynamicAmounts.creaturesDiedThisTurnMatching(GameObjectFilter.Creature.nontoken().ownedByYou())) shouldBe 2
    }

    test("a record with no frozen owner never matches an owner filter") {
        val d = driver()
        d.record(d.player1, creatureDeath().copy(controllerId = d.player1))
        d.eval(DynamicAmounts.creaturesDiedThisTurnMatching(yours)) shouldBe 0
    }

    test("round-trips through serialization") {
        val amount: DynamicAmount = DynamicAmount.CreaturesDiedThisTurnMatching(yours.nontoken(), Player.You)
        Json.decodeFromString(DynamicAmount.serializer(), Json.encodeToString(DynamicAmount.serializer(), amount)) shouldBe amount
    }
})

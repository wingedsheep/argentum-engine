package com.wingedsheep.engine.predicates

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.components.player.EnteredPermanentRecord
import com.wingedsheep.engine.state.components.player.PermanentsEnteredUnderControlThisTurnComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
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
 * [DynamicAmount.PermanentsEnteredUnderControlThisTurn] counts the per-player entry log
 * ([PermanentsEnteredUnderControlThisTurnComponent]) matched against a filter. Each record freezes
 * the permanent's characteristics as it entered, so the count is turn history: a permanent that has
 * since died still counts, a re-entry counts again (CR 400.7), and [Player.EachOpponent] sums every
 * opponent's log.
 */
class PermanentsEnteredUnderControlThisTurnTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.eval(amount: DynamicAmount, me: EntityId = player1): Int =
        PredicateEvaluator(cardRegistry = null).amounts.evaluate(state, amount, EffectContext(sourceId = null, controllerId = me))

    fun GameTestDriver.cast(player: EntityId, name: String, color: Color): EntityId {
        val card = putCardInHand(player, name)
        giveMana(player, color, 1)
        castSpell(player, card).error shouldBe null
        bothPass()
        return findPermanent(player, name)!!
    }

    val green = GameObjectFilter.Creature.withColor(Color.GREEN)

    test("zero when nothing has entered") {
        driver().eval(DynamicAmounts.permanentsEnteredUnderControlThisTurn(green)) shouldBe 0
    }

    test("matches each entry's colour and type, and reads only the named player's log") {
        val d = driver()
        d.cast(d.player1, "Llanowar Elves", Color.GREEN)
        d.cast(d.player1, "Savannah Lions", Color.WHITE)

        d.eval(DynamicAmounts.permanentsEnteredUnderControlThisTurn(green)) shouldBe 1
        d.eval(DynamicAmounts.permanentsEnteredUnderControlThisTurn(GameObjectFilter.Creature)) shouldBe 2
        d.eval(DynamicAmounts.permanentsEnteredUnderControlThisTurn(GameObjectFilter.Artifact)) shouldBe 0
        // From the other seat they entered under an opponent's control.
        d.eval(DynamicAmounts.permanentsEnteredUnderControlThisTurn(green, Player.EachOpponent), me = d.player2) shouldBe 1
        d.eval(DynamicAmounts.permanentsEnteredUnderControlThisTurn(green, Player.EachOpponent)) shouldBe 0
    }

    test("an entry stays counted after the permanent dies") {
        val d = driver()
        val elves = d.cast(d.player1, "Llanowar Elves", Color.GREEN)
        val bolt = d.putCardInHand(d.player1, "Lightning Bolt")
        d.giveMana(d.player1, Color.RED, 1)
        d.castSpell(d.player1, bolt, targets = listOf(elves)).error shouldBe null
        d.bothPass()
        d.findPermanent(d.player1, "Llanowar Elves") shouldBe null

        d.eval(DynamicAmounts.permanentsEnteredUnderControlThisTurn(green)) shouldBe 1
    }

    test("a record without a frozen snapshot still matches by its recorded types and token status") {
        val d = driver()
        d.replaceState(
            d.state.updateEntity(d.player1) {
                it.with(
                    PermanentsEnteredUnderControlThisTurnComponent(
                        listOf(
                            EnteredPermanentRecord(EntityId.of("a"), setOf(CardType.ARTIFACT)),
                            EnteredPermanentRecord(EntityId.of("b"), setOf(CardType.ARTIFACT, CardType.CREATURE), isToken = true),
                        )
                    )
                )
            }
        )
        d.eval(DynamicAmounts.permanentsEnteredUnderControlThisTurn(GameObjectFilter.Artifact)) shouldBe 2
        d.eval(DynamicAmounts.permanentsEnteredUnderControlThisTurn(GameObjectFilter.Creature.token())) shouldBe 1
        // Its colour was never recorded, so a colour filter can't match it.
        d.eval(DynamicAmounts.permanentsEnteredUnderControlThisTurn(GameObjectFilter.Artifact.withColor(Color.GREEN))) shouldBe 0
    }

    test("round-trips through serialization") {
        val amount: DynamicAmount = DynamicAmount.PermanentsEnteredUnderControlThisTurn(Player.EachOpponent, green)
        Json.decodeFromString(DynamicAmount.serializer(), Json.encodeToString(DynamicAmount.serializer(), amount)) shouldBe amount
    }
})

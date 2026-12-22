package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ody.cards.Zombify
import com.wingedsheep.mtg.sets.definitions.tsp.cards.CoalStoker
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Coal Stoker (TSP #150) — "When this creature enters, if you cast it from your hand, add {R}{R}{R}."
 *
 * Cast from hand, the trigger goes on the stack (it isn't a mana ability) and adds three red when it
 * resolves. Put onto the battlefield without being cast (Zombify), it doesn't trigger at all.
 */
class CoalStokerScenarioTest : FunSpec({

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(CoalStoker, Zombify))
        initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.red(player: EntityId): Int =
        state.getEntity(player)?.get<ManaPoolComponent>()?.red ?: 0

    test("cast from hand, its enters trigger uses the stack and adds RRR") {
        val d = driver()
        val me = d.player1

        val stoker = d.putCardInHand(me, "Coal Stoker")
        d.giveMana(me, Color.RED, 4)
        d.castSpell(me, stoker).error shouldBe null
        d.red(me) shouldBe 0

        d.bothPass() // the creature spell resolves; the trigger goes on the stack
        d.findPermanent(me, "Coal Stoker") shouldNotBe null
        d.state.stack.size shouldBe 1
        d.red(me) shouldBe 0

        d.bothPass() // the trigger resolves
        d.state.stack.isEmpty() shouldBe true
        d.red(me) shouldBe 3
    }

    test("put onto the battlefield from the graveyard without being cast, it adds nothing") {
        val d = driver()
        val me = d.player1

        val stoker = d.putCardInGraveyard(me, "Coal Stoker")
        val zombify = d.putCardInHand(me, "Zombify")
        d.giveMana(me, Color.BLACK, 4)
        d.castSpellWithTargets(me, zombify, listOf(ChosenTarget.Card(stoker, me, Zone.GRAVEYARD))).error shouldBe null

        d.bothPass() // Zombify resolves; Coal Stoker enters uncast
        d.findPermanent(me, "Coal Stoker") shouldBe stoker
        d.state.stack.isEmpty() shouldBe true
        d.red(me) shouldBe 0
    }
})

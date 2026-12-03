package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ForetellCard
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.clb.cards.DelayedBlastFireball
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

class DelayedBlastFireballScenarioTest : FunSpec({

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + DelayedBlastFireball)
        initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while ((state.pendingDecision != null || state.stack.isNotEmpty()) && guard < 50) {
            bothPass()
            guard++
        }
    }

    fun GameTestDriver.advanceToMyNextMain(me: EntityId) {
        val startTurn = state.turnNumber
        do {
            passPriorityUntil(Step.END)
            bothPass()
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        } while (activePlayer != me || state.turnNumber == startTurn)
    }

    test("cast from hand: 2 damage to each opponent and each creature they control") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val mine = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        val bears = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        val courser = d.putCreatureOnBattlefield(opp, "Centaur Courser")

        val fireball = d.putCardInHand(me, "Delayed Blast Fireball")
        d.giveMana(me, Color.RED, 3)
        d.castSpell(me, fireball).outcome shouldBe Outcome.Done
        d.resolveStack()

        d.getLifeTotal(opp) shouldBe 18
        d.getLifeTotal(me) shouldBe 20
        d.state.getBattlefield() shouldNotContain bears
        d.state.getBattlefield() shouldContain courser
        d.state.getBattlefield() shouldContain mine
    }

    test("cast from exile after foretelling: 5 damage instead") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)

        val fireball = d.putCardInHand(me, "Delayed Blast Fireball")
        d.giveMana(me, Color.RED, 2)
        d.submitSuccess(ForetellCard(me, fireball))
        d.getExile(me) shouldContain fireball

        d.advanceToMyNextMain(me)
        val mine = d.putCreatureOnBattlefield(me, "Centaur Courser")
        val courser = d.putCreatureOnBattlefield(opp, "Centaur Courser")

        d.giveMana(me, Color.RED, 6)
        d.castSpell(me, fireball).outcome shouldBe Outcome.Done
        d.resolveStack()

        d.getLifeTotal(opp) shouldBe 15
        d.getLifeTotal(me) shouldBe 20
        d.state.getBattlefield() shouldNotContain courser
        d.state.getBattlefield() shouldContain mine
    }
})

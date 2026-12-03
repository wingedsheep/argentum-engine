package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.usg.cards.YawgmothsWill
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

class YawgmothsWillScenarioTest : FunSpec({

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + YawgmothsWill)
        initMirrorMatch(deck = Deck.of("Swamp" to 40), skipMulligans = true)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun resolve(d: GameTestDriver) {
        var guard = 0
        while (d.pendingDecision == null && d.state.stack.isNotEmpty() && guard++ < 10) d.bothPass()
    }

    fun castWill(d: GameTestDriver, player: EntityId): EntityId {
        val will = d.putCardInHand(player, "Yawgmoth's Will")
        d.giveMana(player, Color.BLACK, 3)
        d.castSpell(player, will).error shouldBe null
        resolve(d)
        return will
    }

    test("Yawgmoth's Will exiles itself as it finishes resolving") {
        val d = driver()
        val me = d.activePlayer!!

        val will = castWill(d, me)

        d.getExile(me) shouldContain will
        d.getGraveyard(me) shouldNotContain will
    }

    test("a spell cast from the graveyard resolves and is exiled instead of returning there") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        castWill(d, me)

        val bolt = d.putCardInGraveyard(me, "Lightning Bolt")
        d.giveMana(me, Color.RED, 1)
        d.castSpell(me, bolt, targets = listOf(opp)).error shouldBe null
        resolve(d)

        d.getLifeTotal(opp) shouldBe 17
        d.getExile(me) shouldContain bolt
        d.getGraveyard(me) shouldNotContain bolt
    }

    test("a land can be played from the graveyard") {
        val d = driver()
        val me = d.activePlayer!!
        castWill(d, me)

        val swamp = d.putCardInGraveyard(me, "Swamp")
        d.playLand(me, swamp).error shouldBe null

        d.state.getBattlefield() shouldContain swamp
    }

    test("the permissions end with the turn") {
        val d = driver()
        val me = d.activePlayer!!
        castWill(d, me)

        d.passPriorityUntil(Step.END)
        d.bothPass()

        d.state.grantedReplacementEffects.isEmpty() shouldBe true
        d.state.grantedStaticAbilities.none {
            it.ability is MayCastFromGraveyard
        } shouldBe true
    }
})

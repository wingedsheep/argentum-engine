package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.all.cards.DeathSpark
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class DeathSparkScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCard(DeathSpark)
        initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 1)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("only the card immediately above matters, even if it is not the top card") {
        val d = driver()
        val me = d.player1
        val spark = d.putCardInGraveyard(me, "Death Spark")
        d.putCardInGraveyard(me, "Grizzly Bears")
        d.putCardInGraveyard(me, "Mountain")
        d.putLandOnBattlefield(me, "Mountain")
        d.passPriorityUntil(Step.UPKEEP, me)
        d.stackSize shouldBe 1
        d.bothPass()
        d.submitYesNo(me, true).error shouldBe null
        if (d.pendingDecision is SelectManaSourcesDecision) d.submitManaAutoPayOrDecline(me, true)
        d.getHand(me).contains(spark) shouldBe true
    }

    test("a creature separated by a land cannot recover the spell") {
        val d = driver()
        val me = d.player1
        d.putCardInGraveyard(me, "Death Spark")
        d.putCardInGraveyard(me, "Mountain")
        d.putCardInGraveyard(me, "Grizzly Bears")
        d.putLandOnBattlefield(me, "Mountain")
        d.passPriorityUntil(Step.UPKEEP, me)
        d.stackSize shouldBe 0
    }

    test("a game holding it asks for graveyard order") {
        DeathSpark.readsGraveyardOrder shouldBe true
    }
})

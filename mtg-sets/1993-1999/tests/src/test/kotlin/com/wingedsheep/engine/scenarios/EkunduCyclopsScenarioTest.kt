package com.wingedsheep.engine.scenarios

import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class EkunduCyclopsScenarioTest : FunSpec({
    test("a creature able to join an attack must be included") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val b = d.player2
        val giant = d.putCreatureOnBattlefield(a, "Hill Giant")
        val cyclops = d.putCreatureOnBattlefield(a, "Ekundu Cyclops")
        d.removeSummoningSickness(giant)
        d.removeSummoningSickness(cyclops)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        (d.declareAttackers(a, listOf(giant), b).error != null) shouldBe true
        d.declareAttackers(a, listOf(giant, cyclops), b).outcome shouldBe Outcome.Done
    }

    test("an attacker that must attack drags the Cyclops into the mandatory list") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        val juggernaut = d.putCreatureOnBattlefield(a, "Juggernaut")
        val cyclops = d.putCreatureOnBattlefield(a, "Ekundu Cyclops")
        d.removeSummoningSickness(juggernaut)
        d.removeSummoningSickness(cyclops)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        val attack = LegalActionEnumerator.create(d.cardRegistry).enumerate(d.state, a)
            .single { it.actionType == "DeclareAttackers" }
        attack.mandatoryAttackers.orEmpty() shouldContainExactlyInAnyOrder listOf(juggernaut, cyclops)
    }

    test("alone, it may stay home") {
        val d = GameTestDriver()
        d.registerCards(TestCards.all)
        d.initMirrorMatch(Deck.of("Mountain" to 40))
        val a = d.player1
        d.removeSummoningSickness(d.putCreatureOnBattlefield(a, "Ekundu Cyclops"))
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(a, emptyMap()).outcome shouldBe Outcome.Done
    }
})

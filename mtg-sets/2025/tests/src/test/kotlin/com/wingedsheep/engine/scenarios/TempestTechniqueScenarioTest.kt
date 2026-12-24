package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tdc.cards.TempestTechnique
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class TempestTechniqueScenarioTest : FunSpec({
    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + TempestTechnique)
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("a storm copy enters as an Aura token and each Aura counts both enchantments") {
        val d = game()
        val me = d.player1
        val bear = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        d.giveMana(me, Color.GREEN, 2)
        d.castSpell(me, d.putCardInHand(me, "Grizzly Bears")).error shouldBe null
        d.bothPass()
        d.giveMana(me, Color.WHITE, 4)
        d.castSpell(me, d.putCardInHand(me, TempestTechnique.name), listOf(bear)).error shouldBe null
        d.bothPass()
        d.submitTargetSelection(me, listOf(bear)).error shouldBe null
        d.bothPass()
        d.bothPass()
        d.getPermanents(me).size shouldBe 4
        d.state.projectedState.getPower(bear) shouldBe 6
    }
})

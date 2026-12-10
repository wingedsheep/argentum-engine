package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.RivalsDuel
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Rivals' Duel — "Choose two target creatures that share no creature types. Those creatures fight
 * each other." The two may share a controller (the card's ruling).
 */
class RivalsDuelScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + RivalsDuel)
        driver.initMirrorMatch(deck = Deck.of("Mountain" to 40))
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    test("two creatures that share no creature type fight, even under one controller") {
        val d = driver()
        val force = d.putCreatureOnBattlefield(d.player1, "Force of Nature")   // 5/5 Elemental
        val centaur = d.putCreatureOnBattlefield(d.player1, "Centaur Courser") // 3/3 Centaur Warrior
        val spell = d.putCardInHand(d.player1, "Rivals' Duel")
        d.giveMana(d.player1, Color.RED, 4)

        d.castSpell(d.player1, spell, listOf(force, centaur)).error.shouldBeNull()
        d.bothPass()

        d.findPermanent(d.player1, "Centaur Courser").shouldBeNull()
        d.findPermanent(d.player1, "Force of Nature").shouldNotBeNull()
        d.state.getEntity(force)!!.get<com.wingedsheep.engine.state.components.battlefield.DamageComponent>()
            ?.amount shouldBe 3
    }

    test("two creatures sharing a creature type can't be chosen") {
        val d = driver()
        val centaur = d.putCreatureOnBattlefield(d.player1, "Centaur Courser") // Centaur Warrior
        val phantom = d.putCreatureOnBattlefield(d.player2, "Phantom Warrior")  // Illusion Warrior
        val spell = d.putCardInHand(d.player1, "Rivals' Duel")
        d.giveMana(d.player1, Color.RED, 4)

        d.castSpell(d.player1, spell, listOf(centaur, phantom)).error.shouldNotBeNull()
        d.legalActions(d.player1).none { (it.action as? CastSpell)?.cardId == spell } shouldBe true
    }
})

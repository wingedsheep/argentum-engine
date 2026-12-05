package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.player.AnchoredAdditionalPhasesComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * World at War (ROE #172) — {3}{R}{R} Sorcery.
 *
 * "After the second main phase this turn, there's an additional combat phase followed by an
 * additional main phase. At the beginning of that combat, untap all creatures that attacked this
 * turn. Rebound"
 *
 * Cast precombat, the extra combat still waits for the postcombat main phase; its beginning untaps
 * the creatures that attacked in the natural combat (not at resolution, unlike Relentless Assault);
 * cast from hand it rebounds, and the free recast in the next upkeep sets the extra phases up again.
 */
class WorldAtWarScenarioTest : FunSpec({

    fun newGame(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all)
        initMirrorMatch(Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.attack(creature: com.wingedsheep.sdk.model.EntityId) {
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(player1, listOf(creature), player2).error shouldBe null
        passPriorityUntil(Step.END_COMBAT)
    }

    test("cast precombat: attack, postcombat main, then an extra combat that untaps the attackers, then an extra main") {
        val d = newGame()
        val courser = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        d.removeSummoningSickness(courser)

        val spell = d.putCardInHand(d.player1, "World at War")
        d.giveMana(d.player1, Color.RED, 5)
        d.castSpell(d.player1, spell).error shouldBe null
        d.bothPass()
        d.state.stack.shouldBeEmpty()
        withClue("cast from hand, rebound exiles it") { d.getExileCardNames(d.player1) shouldContain "World at War" }

        withClue("the next combat is the natural one: nothing triggers at its beginning") {
            d.passPriorityUntil(Step.BEGIN_COMBAT)
            d.state.stack.shouldBeEmpty()
        }
        d.attack(courser)
        d.getLifeTotal(d.player2) shouldBe 17
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        d.isTapped(courser) shouldBe true

        d.bothPass()
        withClue("after the postcombat main phase: the extra combat, its untap trigger on the stack") {
            d.state.step shouldBe Step.BEGIN_COMBAT
            d.state.stack.size shouldBe 1
        }
        d.bothPass()
        d.isTapped(courser) shouldBe false

        d.attack(courser)
        d.getLifeTotal(d.player2) shouldBe 14
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        withClue("the extra main phase, then the end step") {
            d.bothPass()
            d.state.step shouldBe Step.END
        }
    }

    test("the rebound recast in the next upkeep sets the extra phases up for that turn") {
        val d = newGame()
        val spell = d.putCardInHand(d.player1, "World at War")
        d.giveMana(d.player1, Color.RED, 5)
        d.castSpell(d.player1, spell).error shouldBe null
        d.bothPass()

        d.passPriorityUntil(Step.UPKEEP, d.player2)
        d.passPriorityUntil(Step.UPKEEP, d.player1)
        var guard = 0
        while ((d.state.stack.isNotEmpty() || d.pendingDecision != null) && guard++ < 10) {
            if (d.pendingDecision is YesNoDecision) d.submitYesNo(d.player1, true).error shouldBe null
            else d.bothPass()
        }
        withClue("recast from exile: it resolved and went to the graveyard, holding the extra phases") {
            d.getExileCardNames(d.player1).contains("World at War") shouldBe false
            d.state.getEntity(d.player1)?.has<AnchoredAdditionalPhasesComponent>() shouldBe true
        }
        d.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        d.bothPass()
        d.state.step shouldBe Step.BEGIN_COMBAT
    }
})

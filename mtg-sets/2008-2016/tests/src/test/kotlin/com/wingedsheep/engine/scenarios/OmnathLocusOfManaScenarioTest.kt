package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Omnath, Locus of Mana (WWK) — "You don't lose unspent green mana as steps and phases end.
 * Omnath gets +1/+1 for each unspent green mana you have."
 */
class OmnathLocusOfManaScenarioTest : FunSpec({

    fun newGame(): Pair<GameTestDriver, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        driver.initMirrorMatch(deck = Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver to driver.activePlayer!!
    }

    fun GameTestDriver.pt(id: EntityId): Pair<Int?, Int?> =
        state.projectedState.getPower(id) to state.projectedState.getToughness(id)

    test("Omnath grows with green mana only, and keeps it across a phase boundary") {
        val (driver, you) = newGame()
        val omnath = driver.putCreatureOnBattlefield(you, "Omnath, Locus of Mana")
        driver.pt(omnath) shouldBe (1 to 1)

        driver.giveMana(you, Color.GREEN, 3)
        driver.giveMana(you, Color.RED, 2)
        driver.pt(omnath) shouldBe (4 to 4)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)

        val pool = driver.state.getEntity(you)?.get<ManaPoolComponent>()
        pool?.green shouldBe 3 // retained by Omnath
        pool?.red shouldBe 0   // other colours still empty
        driver.pt(omnath) shouldBe (4 to 4)
    }
})

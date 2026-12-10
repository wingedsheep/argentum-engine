package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mor.cards.LeafCrownedElder
import com.wingedsheep.mtg.sets.definitions.mor.cards.WolfSkullShaman
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Leaf-Crowned Elder — kinship. Pins the reveal-gated free play: a revealed top card sharing a
 * creature type is cast from the library without paying its mana cost during upkeep (timing
 * ignored), declining the play leaves it on top, and a card sharing no type can't be revealed.
 */
class LeafCrownedElderScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(LeafCrownedElder, WolfSkullShaman))
        driver.initMirrorMatch(deck = Deck.of("Forest" to 20, "Plains" to 20), skipMulligans = true, startingPlayer = 0)
        return driver
    }

    fun topOfLibrary(driver: GameTestDriver, player: EntityId): EntityId? =
        driver.state.getZone(ZoneKey(player, Zone.LIBRARY)).firstOrNull()

    fun onBattlefield(driver: GameTestDriver, player: EntityId, card: EntityId): Boolean =
        card in driver.state.getZone(ZoneKey(player, Zone.BATTLEFIELD))

    /**
     * Put the Elder out with [topCard] on top of your library, advance to your next upkeep and
     * resolve the kinship trigger. The first yes/no is "look", the second is "play". Returns the
     * top card's id.
     */
    fun runKinship(driver: GameTestDriver, topCard: String, reveal: Boolean, play: Boolean): EntityId {
        val you = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        driver.putCreatureOnBattlefield(you, "Leaf-Crowned Elder")
        val top = driver.putCardOnTopOfLibrary(you, topCard)

        driver.passPriorityUntil(Step.UPKEEP, you)
        var yesNos = 0
        var guard = 0
        while (guard++ < 24 && (driver.state.stack.isNotEmpty() || driver.pendingDecision != null)) {
            when (val decision = driver.pendingDecision) {
                null -> driver.bothPass()
                is YesNoDecision -> driver.submitYesNo(you, if (yesNos++ == 0) true else play)
                is SelectCardsDecision -> {
                    val eligible = top in decision.options && top !in decision.nonSelectableOptions
                    driver.submitCardSelection(you, if (reveal && eligible) listOf(top) else emptyList())
                }
                else -> error("unexpected decision $decision")
            }
        }
        driver.state.step shouldBe Step.UPKEEP
        return top
    }

    test("a revealed creature sharing a type is cast for free and resolves") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        // Wolf-Skull Shaman is an Elf Shaman; the Elder is a Treefolk Shaman — they share Shaman.
        val top = runKinship(driver, "Wolf-Skull Shaman", reveal = true, play = true)

        withClue("the Shaman left the library and is on the battlefield, cast during upkeep") {
            onBattlefield(driver, you, top) shouldBe true
            (top in driver.state.getZone(ZoneKey(you, Zone.LIBRARY))) shouldBe false
        }
    }

    test("declining to play the revealed card leaves it on top of the library") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        val top = runKinship(driver, "Wolf-Skull Shaman", reveal = true, play = false)

        onBattlefield(driver, you, top) shouldBe false
        topOfLibrary(driver, you) shouldBe top
    }

    test("a top card sharing no creature type can't be revealed or played") {
        val driver = createDriver()
        val you = driver.activePlayer!!
        // Savannah Lions is a Cat — no type in common with a Treefolk Shaman.
        val top = runKinship(driver, "Savannah Lions", reveal = true, play = true)

        onBattlefield(driver, you, top) shouldBe false
        topOfLibrary(driver, you) shouldBe top
    }
})

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.UrborgTombOfYawgmoth
import com.wingedsheep.mtg.sets.definitions.rav.cards.TempleGarden
import com.wingedsheep.mtg.sets.definitions.tsp.cards.TrompTheDomains
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Tromp the Domains (TSP #230): "Domain — Until end of turn, creatures you control gain trample and
 * get +1/+1 for each basic land type among lands you control."
 */
class TrompTheDomainsScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(TrompTheDomains, TempleGarden, UrborgTombOfYawgmoth))
        d.initMirrorMatch(deck = Deck.of("Forest" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.resolveTromp() {
        val tromp = putCardInHand(player1, "Tromp the Domains")
        giveMana(player1, Color.GREEN, 6)
        castSpell(player1, tromp).error shouldBe null
        bothPass()
    }

    fun GameTestDriver.shouldBeBears(creature: EntityId, bonus: Int, trample: Boolean) {
        state.projectedState.getPower(creature) shouldBe 2 + bonus
        state.projectedState.getToughness(creature) shouldBe 2 + bonus
        state.projectedState.hasKeyword(creature, Keyword.TRAMPLE) shouldBe trample
    }

    test("each of your creatures gets the bonus and trample until end of turn; the opponent's do not") {
        val d = driver()
        val first = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val second = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val theirs = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.putLandOnBattlefield(d.player1, "Forest")
        d.putLandOnBattlefield(d.player1, "Plains")
        d.resolveTromp()

        d.shouldBeBears(first, bonus = 2, trample = true)
        d.shouldBeBears(second, bonus = 2, trample = true)
        d.shouldBeBears(theirs, bonus = 0, trample = false)

        d.passPriorityUntil(Step.UPKEEP)
        d.shouldBeBears(first, bonus = 0, trample = false)
    }

    test("domain counts distinct types, including dual and granted ones, among your lands only") {
        val d = driver()
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        repeat(2) { d.putLandOnBattlefield(d.player1, "Forest") }
        d.putPermanentOnBattlefield(d.player1, "Temple Garden")
        d.putPermanentOnBattlefield(d.player1, "Urborg, Tomb of Yawgmoth")
        d.putLandOnBattlefield(d.player2, "Island")
        d.resolveTromp()

        withClue("Forest, Plains, and the Swamp type Urborg grants") {
            d.shouldBeBears(bears, bonus = 3, trample = true)
        }
    }

    test("with no basic land types the creatures still gain trample") {
        val d = driver()
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.resolveTromp()
        d.shouldBeBears(bears, bonus = 0, trample = true)
    }

    test("the affected creatures and the size of the bonus are locked in at resolution") {
        val d = driver()
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putLandOnBattlefield(d.player1, "Forest")
        val plains = d.putLandOnBattlefield(d.player1, "Plains")
        d.resolveTromp()

        val late = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putLandOnBattlefield(d.player1, "Island")
        d.putLandOnBattlefield(d.player1, "Swamp")
        withClue("gaining land types later doesn't grow the bonus") {
            d.shouldBeBears(bears, bonus = 2, trample = true)
        }
        withClue("a creature that arrives later is unaffected") {
            d.shouldBeBears(late, bonus = 0, trample = false)
        }

        d.moveToGraveyard(plains)
        d.moveToGraveyard(d.state.getBattlefield().first { d.getCardName(it) == "Swamp" })
        d.moveToGraveyard(d.state.getBattlefield().first { d.getCardName(it) == "Island" })
        withClue("losing land types later doesn't shrink it") {
            d.shouldBeBears(bears, bonus = 2, trample = true)
        }
    }
})

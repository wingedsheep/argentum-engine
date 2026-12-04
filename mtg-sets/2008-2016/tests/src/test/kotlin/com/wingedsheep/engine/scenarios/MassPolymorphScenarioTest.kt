package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.m11.cards.MassPolymorph
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * Mass Polymorph (M11 #64) — {5}{U} Sorcery.
 *
 *   "Exile all creatures you control, then reveal cards from the top of your library until you
 *    reveal that many creature cards. Put all creature cards revealed this way onto the
 *    battlefield, then shuffle the rest of the revealed cards into your library."
 *
 * "That many" is the number of creatures actually exiled; only the caster's creatures go.
 */
class MassPolymorphScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + MassPolymorph)
        d.initMirrorMatch(Deck.of("Island" to 40))
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        repeat(6) { d.putLandOnBattlefield(d.player1, "Island") }
        return d
    }

    fun GameTestDriver.cast() {
        val spell = putCardInHand(player1, "Mass Polymorph")
        castSpell(player1, spell).error shouldBe null
        var guard = 0
        while (guard++ < 10 && stackSize > 0) bothPass()
    }

    fun GameTestDriver.battlefield(player: EntityId) =
        state.getZone(ZoneKey(player, Zone.BATTLEFIELD))

    fun GameTestDriver.library() = state.getZone(ZoneKey(player1, Zone.LIBRARY))

    test("exiles your creatures and puts that many revealed creature cards onto the battlefield") {
        val d = driver()
        val bears = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val giant = d.putCreatureOnBattlefield(d.player1, "Hill Giant")
        val theirs = d.putCreatureOnBattlefield(d.player2, "Centaur Courser")
        // Top to bottom: Island, Grizzly Bears, Island, Hill Giant, Centaur Courser.
        val deepCourser = d.putCardOnTopOfLibrary(d.player1, "Centaur Courser")
        val newGiant = d.putCardOnTopOfLibrary(d.player1, "Hill Giant")
        val island = d.putCardOnTopOfLibrary(d.player1, "Island")
        val newBears = d.putCardOnTopOfLibrary(d.player1, "Grizzly Bears")
        d.putCardOnTopOfLibrary(d.player1, "Island")

        d.cast()

        d.getExile(d.player1) shouldContainAll listOf(bears, giant)
        withClue("an opponent's creature is not yours to exile") { d.battlefield(d.player2) shouldContain theirs }
        withClue("two exiled, so the first two creature cards enter") {
            d.battlefield(d.player1) shouldContainAll listOf(newBears, newGiant)
            d.battlefield(d.player1) shouldNotContain deepCourser
        }
        withClue("the third creature card was never revealed; noncreature reveals are shuffled back") {
            d.library() shouldContainAll listOf(deepCourser, island)
        }
    }

    test("with no creatures to exile, nothing is revealed and nothing enters") {
        val d = driver()
        val bears = d.putCardOnTopOfLibrary(d.player1, "Grizzly Bears")
        val before = d.battlefield(d.player1).size

        d.cast()

        d.battlefield(d.player1).size shouldBe before
        d.library() shouldContain bears
    }

    test("a library short on creature cards is revealed whole and every creature card enters") {
        val d = driver()
        d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putCreatureOnBattlefield(d.player1, "Hill Giant")
        d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        val onlyCreature = d.putCardOnTopOfLibrary(d.player1, "Hill Giant")
        val librarySize = d.library().size

        d.cast()

        d.battlefield(d.player1) shouldContain onlyCreature
        withClue("only the one creature card left the library") { d.library().size shouldBe librarySize - 1 }
        d.getExile(d.player1).size shouldBe 3
    }
})

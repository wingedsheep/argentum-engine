package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.isd.cards.MirrorMadPhantasm
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

/**
 * Mirror-Mad Phantasm (ISD #68) — "{1}{U}: This creature's owner shuffles it into their library.
 * If that player does, they reveal cards from the top of that library until a card named
 * Mirror-Mad Phantasm is revealed. The player puts that card onto the battlefield and all other
 * cards revealed this way into their graveyard."
 *
 * Pins the three things the script has to get right: the dig finds the Phantasm itself and mills
 * only what sat above it; the *owner* (not the activating controller) shuffles, digs and gets the
 * Phantasm back; and "if that player does" — a Phantasm that left the battlefield before the
 * ability resolved reveals nothing.
 */
class MirrorMadPhantasmScenarioTest : FunSpec({
    fun driver() = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(MirrorMadPhantasm))
        it.initMirrorMatch(Deck.of("Island" to 40), skipMulligans = true, startingPlayer = 0)
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    val abilityId = MirrorMadPhantasm.activatedAbilities.first().id

    fun GameTestDriver.activate(phantasm: EntityId) {
        giveMana(player1, Color.BLUE, 2)
        submit(ActivateAbility(player1, phantasm, abilityId)).error shouldBe null
    }

    fun GameTestDriver.phantasmsOnBattlefield(): List<EntityId> =
        state.getBattlefield().filter { getCardName(it) == "Mirror-Mad Phantasm" }

    test("shuffles itself in, mills everything above it, and returns to the battlefield") {
        val d = driver()
        val phantasm = d.putCreatureOnBattlefield(d.player1, "Mirror-Mad Phantasm")
        val librarySize = d.state.getLibrary(d.player1).size

        d.activate(phantasm)
        d.bothPass()

        val back = d.phantasmsOnBattlefield()
        back shouldHaveSize 1
        d.getController(back.single()) shouldBe d.player1
        val graveyard = d.getGraveyardCardNames(d.player1)
        graveyard.all { it == "Island" } shouldBe true
        // Every card that left the library went to the graveyard, except the Phantasm itself.
        (d.state.getLibrary(d.player1).size + graveyard.size) shouldBe librarySize
    }

    test("a stolen Phantasm is shuffled into, dug from, and returned under its owner's control") {
        val d = driver()
        val phantasm = d.putCreatureOnBattlefield(d.player2, "Mirror-Mad Phantasm")
        d.replaceState(d.state.updateEntity(phantasm) { it.with(ControllerComponent(d.player1)) })
        d.removeSummoningSickness(phantasm)
        val myLibrary = d.state.getLibrary(d.player1).size
        val theirLibrary = d.state.getLibrary(d.player2).size

        d.activate(phantasm)
        d.bothPass()

        val back = d.phantasmsOnBattlefield()
        back shouldHaveSize 1
        d.getController(back.single()) shouldBe d.player2
        d.state.getLibrary(d.player1).size shouldBe myLibrary
        d.getGraveyardCardNames(d.player1).shouldBeEmpty()
        val theirGraveyard = d.getGraveyardCardNames(d.player2)
        theirGraveyard.all { it == "Island" } shouldBe true
        (d.state.getLibrary(d.player2).size + theirGraveyard.size) shouldBe theirLibrary
    }

    test("if the Phantasm left the battlefield before resolution, nothing is revealed or milled") {
        val d = driver()
        val phantasm = d.putCreatureOnBattlefield(d.player1, "Mirror-Mad Phantasm")
        val librarySize = d.state.getLibrary(d.player1).size

        d.activate(phantasm)
        d.moveToGraveyard(phantasm)
        d.bothPass()

        d.phantasmsOnBattlefield().shouldBeEmpty()
        d.state.getLibrary(d.player1).size shouldBe librarySize
        d.getGraveyardCardNames(d.player1) shouldContainExactly listOf("Mirror-Mad Phantasm")
    }
})

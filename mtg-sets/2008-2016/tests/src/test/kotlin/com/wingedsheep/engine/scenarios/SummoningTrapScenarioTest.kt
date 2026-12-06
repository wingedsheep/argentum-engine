package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.lea.cards.Counterspell
import com.wingedsheep.mtg.sets.definitions.lea.cards.GiantGrowth
import com.wingedsheep.mtg.sets.definitions.lea.cards.GrizzlyBears
import com.wingedsheep.mtg.sets.definitions.zen.cards.SummoningTrap
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Summoning Trap (ZEN #184) — "If a creature spell you cast this turn was countered by a spell or
 * ability an opponent controlled, you may pay {0} rather than pay this spell's mana cost. Look at the
 * top seven cards of your library. You may put a creature card from among them onto the battlefield.
 * Put the rest on the bottom of your library in any order."
 *
 * An opponent's Counterspell on your Grizzly Bears springs it for {0}; countering your own creature
 * spell, or an opponent countering your noncreature spell, doesn't. The full {4}{G}{G} always works.
 */
class SummoningTrapScenarioTest : FunSpec({

    fun newGame(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(SummoningTrap, Counterspell, GrizzlyBears, GiantGrowth))
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.resolveStack() {
        var guard = 0
        while (stackSize > 0 && guard++ < 20) bothPass()
    }

    /** [counterer] answers the spell on top of the stack with Counterspell. */
    fun GameTestDriver.counterspell(counterer: EntityId, spell: EntityId) {
        if (priorityPlayer != counterer) passPriority(getOpponent(counterer))
        giveMana(counterer, Color.BLUE, 2)
        val card = putCardInHand(counterer, "Counterspell")
        castSpellWithTargets(counterer, card, listOf(ChosenTarget.Spell(spell))).error shouldBe null
        resolveStack()
    }

    fun GameTestDriver.castBears(you: EntityId): EntityId {
        val bears = putCardInHand(you, "Grizzly Bears")
        giveMana(you, Color.GREEN, 2)
        castSpell(you, bears).error shouldBe null
        return bears
    }

    fun freeTrap(you: EntityId, trap: EntityId) = CastSpell(
        playerId = you,
        cardId = trap,
        useAlternativeCost = true,
        alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
    )

    /** Resolves the Trap, taking [creature] from the looked-at cards. */
    fun GameTestDriver.resolveTrapTaking(you: EntityId, creature: EntityId) {
        var guard = 0
        while ((pendingDecision != null || stackSize > 0) && guard++ < 40) {
            val decision = pendingDecision
            if (decision is SelectCardsDecision && creature in decision.options) {
                submitCardSelection(you, listOf(creature)).error shouldBe null
            } else if (decision != null) autoResolveDecision() else bothPass()
        }
    }

    test("after an opponent counters your creature spell, it costs {0} and puts a creature onto the battlefield") {
        val d = newGame()
        val you = d.activePlayer!!
        val opponent = d.getOpponent(you)
        val bears = d.castBears(you)
        d.counterspell(opponent, bears)
        d.getGraveyard(you).contains(bears) shouldBe true

        val marker = d.putCardOnTopOfLibrary(you, "Giant Growth")
        val hidden = d.putCardOnTopOfLibrary(you, "Grizzly Bears")
        val trap = d.putCardInHand(you, "Summoning Trap")
        d.submit(freeTrap(you, trap)).error shouldBe null
        d.resolveTrapTaking(you, hidden)

        withClue("the looked-at Bears entered the battlefield") {
            d.getCreatures(you).contains(hidden) shouldBe true
        }
        withClue("the other six looked-at cards went to the bottom") {
            d.state.getLibrary(you).takeLast(6).contains(marker) shouldBe true
        }
    }

    test("countering an opponent's creature spell doesn't spring your own Trap") {
        val d = newGame()
        val opponent = d.activePlayer!!
        val you = d.getOpponent(opponent)
        val bears = d.castBears(opponent)
        d.counterspell(you, bears)
        d.getGraveyard(opponent).contains(bears) shouldBe true

        val trap = d.putCardInHand(you, "Summoning Trap")
        d.submit(freeTrap(you, trap)).error shouldNotBe null
    }

    test("countering your own creature spell isn't an opponent's counter") {
        val d = newGame()
        val you = d.activePlayer!!
        val bears = d.castBears(you)
        d.giveMana(you, Color.BLUE, 2)
        val counter = d.putCardInHand(you, "Counterspell")
        d.castSpellWithTargets(you, counter, listOf(ChosenTarget.Spell(bears))).error shouldBe null
        d.resolveStack()
        d.getGraveyard(you).contains(bears) shouldBe true

        val trap = d.putCardInHand(you, "Summoning Trap")
        d.submit(freeTrap(you, trap)).error shouldNotBe null
    }

    test("an opponent countering your noncreature spell doesn't spring it — the full cost still works") {
        val d = newGame()
        val you = d.activePlayer!!
        val opponent = d.getOpponent(you)
        val lions = d.putCreatureOnBattlefield(you, "Savannah Lions")
        val growth = d.putCardInHand(you, "Giant Growth")
        d.giveMana(you, Color.GREEN, 1)
        d.castSpell(you, growth, targets = listOf(lions)).error shouldBe null
        d.counterspell(opponent, growth)

        val trap = d.putCardInHand(you, "Summoning Trap")
        withClue("a countered instant is no trap") { d.submit(freeTrap(you, trap)).error shouldNotBe null }

        val hidden = d.putCardOnTopOfLibrary(you, "Grizzly Bears")
        d.giveMana(you, Color.GREEN, 2)
        d.giveColorlessMana(you, 4)
        d.castSpell(you, trap).error shouldBe null
        d.resolveTrapTaking(you, hidden)
        d.getCreatures(you).contains(hidden) shouldBe true
    }
})

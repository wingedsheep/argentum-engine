package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mir.cards.RampantGrowth
import com.wingedsheep.mtg.sets.definitions.zen.cards.ArchiveTrap
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Archive Trap (ZEN #41) — "If an opponent searched their library this turn, you may pay {0} rather
 * than pay this spell's mana cost. Target opponent mills thirteen cards."
 *
 * Once the opponent has searched (Rampant Growth), the trap is free and mills thirteen; without an
 * opponent's search — including when only you searched — the {0} cost is refused, while the full
 * {3}{U}{U} still works.
 */
class ArchiveTrapScenarioTest : FunSpec({

    fun newGame(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(ArchiveTrap, RampantGrowth))
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 1)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.resolveAll() {
        var guard = 0
        while ((pendingDecision != null || stackSize > 0) && guard++ < 40) {
            if (pendingDecision != null) autoResolveDecision() else bothPass()
        }
    }

    /** [player] casts Rampant Growth and it resolves: a search of their own library. */
    fun GameTestDriver.rampantGrowth(player: EntityId) {
        val growth = putCardInHand(player, "Rampant Growth")
        giveMana(player, Color.GREEN, 2)
        castSpell(player, growth).error shouldBe null
        resolveAll()
    }

    fun freeTrap(you: EntityId, trap: EntityId, target: EntityId) = CastSpell(
        playerId = you,
        cardId = trap,
        targets = listOf(ChosenTarget.Player(target)),
        useAlternativeCost = true,
        alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
    )

    test("after an opponent searched their library it costs {0} and mills thirteen") {
        val d = newGame()
        val opponent = d.activePlayer!!
        val you = d.getOpponent(opponent)

        d.rampantGrowth(opponent)
        d.passPriority(opponent)

        val graveyardBefore = d.getGraveyard(opponent).size
        val trap = d.putCardInHand(you, "Archive Trap")
        d.submit(freeTrap(you, trap, opponent)).error shouldBe null
        d.resolveAll()

        withClue("thirteen cards milled (Rampant Growth went to the graveyard first)") {
            d.getGraveyard(opponent).size shouldBe graveyardBefore + 13
        }
    }

    test("without an opponent's search the {0} cost is refused, but the full cost still mills") {
        val d = newGame()
        val opponent = d.activePlayer!!
        val you = d.getOpponent(opponent)
        d.passPriority(opponent)

        val trap = d.putCardInHand(you, "Archive Trap")
        withClue("no search, no trap") {
            d.submit(freeTrap(you, trap, opponent)).error shouldNotBe null
        }

        d.giveMana(you, Color.BLUE, 2)
        d.giveColorlessMana(you, 3)
        d.castSpell(you, trap, targets = listOf(opponent)).error shouldBe null
        d.resolveAll()
        d.getGraveyard(opponent).size shouldBe 13
    }

    test("your own search doesn't spring it") {
        val d = newGame()
        val you = d.activePlayer!!
        val opponent = d.getOpponent(you)

        d.rampantGrowth(you)
        val trap = d.putCardInHand(you, "Archive Trap")
        d.submit(freeTrap(you, trap, opponent)).error shouldNotBe null
    }
})

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.wwk.cards.RicochetTrap
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Ricochet Trap (WWK #87) — "If an opponent cast a blue spell this turn, you may pay {R} rather than
 * pay this spell's mana cost. Change the target of target spell with a single target."
 *
 * Once the opponent has cast a blue spell, the trap costs {R} and sends their Lightning Bolt back at
 * them; without a blue spell the {R} cost is refused but the full {3}{R} still works.
 */
class RicochetTrapScenarioTest : FunSpec({

    fun newGame(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(RicochetTrap))
        initMirrorMatch(Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 1)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** The active opponent casts Lightning Bolt at [you] and passes priority. */
    fun GameTestDriver.opponentBolts(opponent: EntityId, you: EntityId): EntityId {
        val bolt = putCardInHand(opponent, "Lightning Bolt")
        giveMana(opponent, Color.RED, 1)
        castSpell(opponent, bolt, targets = listOf(you)).error shouldBe null
        passPriority(opponent)
        return bolt
    }

    fun cheapTrap(you: EntityId, trap: EntityId, spell: EntityId) = CastSpell(
        playerId = you,
        cardId = trap,
        targets = listOf(ChosenTarget.Spell(spell)),
        useAlternativeCost = true,
        alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
    )

    test("after an opponent's blue spell it costs {R} and redirects their Bolt to them") {
        val d = newGame()
        val opponent = d.activePlayer!!
        val you = d.getOpponent(opponent)

        val warrior = d.putCardInHand(opponent, "Phantom Warrior")
        d.giveMana(opponent, Color.BLUE, 2)
        d.giveColorlessMana(opponent, 1)
        d.castSpell(opponent, warrior).error shouldBe null
        d.bothPass()
        d.findPermanent(opponent, "Phantom Warrior") shouldNotBe null

        val bolt = d.opponentBolts(opponent, you)
        val trap = d.putCardInHand(you, "Ricochet Trap")
        d.giveMana(you, Color.RED, 1)
        d.submit(cheapTrap(you, trap, bolt)).error shouldBe null
        d.bothPass()

        withClue("the new target is chosen on resolution") {
            d.state.pendingDecision shouldNotBe null
        }
        d.submitCardSelection(you, listOf(opponent)).error shouldBe null
        d.bothPass()

        d.getLifeTotal(you) shouldBe 20
        d.getLifeTotal(opponent) shouldBe 17
    }

    test("without a blue spell the {R} cost is refused, but the full cost still redirects") {
        val d = newGame()
        val opponent = d.activePlayer!!
        val you = d.getOpponent(opponent)

        val bolt = d.opponentBolts(opponent, you)
        val trap = d.putCardInHand(you, "Ricochet Trap")
        d.giveMana(you, Color.RED, 1)
        withClue("a red spell doesn't spring the trap") {
            d.submit(cheapTrap(you, trap, bolt)).error shouldNotBe null
        }

        d.giveColorlessMana(you, 3)
        d.castSpellWithTargets(you, trap, listOf(ChosenTarget.Spell(bolt))).error shouldBe null
        d.bothPass()
        d.submitCardSelection(you, listOf(opponent)).error shouldBe null
        d.bothPass()

        d.getLifeTotal(you) shouldBe 20
        d.getLifeTotal(opponent) shouldBe 17
    }
})

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.wwk.cards.RefractionTrap
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Refraction Trap (WWK #17) — "If an opponent cast a red instant or sorcery spell this turn, you may
 * pay {W} rather than pay this spell's mana cost. Prevent the next 3 damage that a source of your
 * choice would deal to you and/or permanents you control this turn. If damage is prevented this way,
 * Refraction Trap deals that much damage to any target."
 *
 * The 3-point pool covers you and your permanents but only the chosen source's damage; what it
 * prevents is dealt to the target chosen on cast.
 */
class RefractionTrapScenarioTest : FunSpec({

    fun newGame(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(RefractionTrap))
        initMirrorMatch(Deck.of("Plains" to 40), skipMulligans = true, startingPlayer = 1)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.resolveAll() {
        var passes = 0
        while (stackSize > 0 && passes++ < 20) {
            val decision = pendingDecision
            if (decision != null) return
            bothPass()
        }
    }

    fun GameTestDriver.chooseSource(you: EntityId, source: EntityId) {
        val decision = pendingDecision
        decision.shouldBeInstanceOf<SelectCardsDecision>()
        decision.options.contains(source) shouldBe true
        submitCardSelection(you, listOf(source)).error shouldBe null
    }

    fun GameTestDriver.damageOn(id: EntityId) = state.getEntity(id)?.get<DamageComponent>()?.amount ?: 0

    fun freeTrap(you: EntityId, trap: EntityId, target: ChosenTarget) = CastSpell(
        playerId = you,
        cardId = trap,
        targets = listOf(target),
        useAlternativeCost = true,
        alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
    )

    test("after an opponent's red instant it costs {W}, prevents the Bolt and refracts it") {
        val d = newGame()
        val opponent = d.activePlayer!!
        val you = d.getOpponent(opponent)
        val enemyBears = d.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        val bolt = d.putCardInHand(opponent, "Lightning Bolt")
        d.giveMana(opponent, Color.RED, 1)
        d.castSpell(opponent, bolt, targets = listOf(you)).error shouldBe null
        d.passPriority(opponent)

        val trap = d.putCardInHand(you, "Refraction Trap")
        d.giveMana(you, Color.WHITE, 1)
        d.submit(freeTrap(you, trap, ChosenTarget.Permanent(enemyBears))).error shouldBe null
        d.bothPass()
        d.chooseSource(you, bolt)
        d.resolveAll()

        d.getLifeTotal(you) shouldBe 20
        d.findPermanent(opponent, "Grizzly Bears") shouldBe null
        d.getLifeTotal(opponent) shouldBe 20
    }

    test("the pool covers your creatures; without a red spell it costs full price") {
        val d = newGame()
        val opponent = d.activePlayer!!
        val you = d.getOpponent(opponent)
        val yourBears = d.putCreatureOnBattlefield(you, "Grizzly Bears")

        // The opponent's green spell doesn't spring the trap: holding priority in response to it,
        // you can't pay {W}.
        val elves = d.putCardInHand(opponent, "Llanowar Elves")
        d.giveMana(opponent, Color.GREEN, 1)
        d.castSpell(opponent, elves).error shouldBe null
        d.passPriority(opponent)
        val trap = d.putCardInHand(you, "Refraction Trap")
        d.giveMana(you, Color.WHITE, 1)
        d.submit(freeTrap(you, trap, ChosenTarget.Player(opponent))).error shouldNotBe null
        d.passPriority(you)
        d.stackSize shouldBe 0

        val bolt = d.putCardInHand(opponent, "Lightning Bolt")
        d.giveMana(opponent, Color.RED, 1)
        d.castSpell(opponent, bolt, targets = listOf(yourBears)).error shouldBe null
        d.passPriority(opponent)

        d.giveMana(you, Color.WHITE, 3)
        d.castSpell(you, trap, targets = listOf(opponent)).error shouldBe null
        d.bothPass()
        d.chooseSource(you, bolt)
        d.resolveAll()

        d.damageOn(yourBears) shouldBe 0
        d.getLifeTotal(opponent) shouldBe 17
    }

    test("damage from a source you didn't choose isn't prevented") {
        val d = newGame()
        val opponent = d.activePlayer!!
        val you = d.getOpponent(opponent)
        val enemyBears = d.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        val bolt = d.putCardInHand(opponent, "Lightning Bolt")
        d.giveMana(opponent, Color.RED, 1)
        d.castSpell(opponent, bolt, targets = listOf(you)).error shouldBe null
        d.passPriority(opponent)

        val trap = d.putCardInHand(you, "Refraction Trap")
        d.giveMana(you, Color.WHITE, 1)
        d.submit(freeTrap(you, trap, ChosenTarget.Player(opponent))).error shouldBe null
        d.bothPass()
        d.chooseSource(you, enemyBears)
        d.resolveAll()

        d.getLifeTotal(you) shouldBe 17
        d.getLifeTotal(opponent) shouldBe 20
    }
})

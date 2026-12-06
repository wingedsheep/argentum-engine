package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.lea.cards.StoneRain
import com.wingedsheep.mtg.sets.definitions.lea.cards.Terror
import com.wingedsheep.mtg.sets.definitions.zen.cards.CobraTrap
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Cobra Trap (ZEN #160) — "If a noncreature permanent under your control was destroyed this turn by
 * a spell or ability an opponent controlled, you may pay {G} rather than pay this spell's mana cost.
 * Create four 1/1 green Snake creature tokens."
 *
 * An opponent's Stone Rain on your land springs it for {G}; an opponent destroying your *creature*
 * (Terror) doesn't, nor does destroying your own land. The full {4}{G}{G} always works.
 */
class CobraTrapScenarioTest : FunSpec({

    fun newGame(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(CobraTrap, StoneRain, Terror))
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 1)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.resolveAll() {
        var guard = 0
        while ((pendingDecision != null || stackSize > 0) && guard++ < 40) {
            if (pendingDecision != null) autoResolveDecision() else bothPass()
        }
    }

    fun GameTestDriver.cast(player: EntityId, name: String, target: EntityId, color: Color) {
        val spell = putCardInHand(player, name)
        giveMana(player, color, 1)
        giveColorlessMana(player, 2)
        castSpell(player, spell, targets = listOf(target)).error shouldBe null
        resolveAll()
    }

    fun freeTrap(you: EntityId, trap: EntityId) = CastSpell(
        playerId = you,
        cardId = trap,
        useAlternativeCost = true,
        alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
    )

    fun GameTestDriver.snakes(player: EntityId): Int =
        getCreatures(player).count { state.projectedState.hasSubtype(it, "Snake") }

    test("after an opponent destroys your land, it costs {G} and makes four Snakes") {
        val d = newGame()
        val opponent = d.activePlayer!!
        val you = d.getOpponent(opponent)
        val forest = d.putPermanentOnBattlefield(you, "Forest")

        d.cast(opponent, "Stone Rain", forest, Color.RED)
        d.passPriority(opponent)

        val trap = d.putCardInHand(you, "Cobra Trap")
        d.giveMana(you, Color.GREEN, 1)
        d.submit(freeTrap(you, trap)).error shouldBe null
        d.resolveAll()

        d.snakes(you) shouldBe 4
    }

    test("an opponent destroying your creature doesn't spring it — the permanent must be noncreature") {
        val d = newGame()
        val opponent = d.activePlayer!!
        val you = d.getOpponent(opponent)
        val lions = d.putCreatureOnBattlefield(you, "Savannah Lions")

        d.cast(opponent, "Terror", lions, Color.BLACK)
        d.passPriority(opponent)

        val trap = d.putCardInHand(you, "Cobra Trap")
        d.giveMana(you, Color.GREEN, 1)
        withClue("a destroyed creature is no trap") { d.submit(freeTrap(you, trap)).error shouldNotBe null }

        d.giveMana(you, Color.GREEN, 1)
        d.giveColorlessMana(you, 4)
        d.castSpell(you, trap).error shouldBe null
        d.resolveAll()
        d.snakes(you) shouldBe 4
    }

    test("destroying your own land isn't an opponent's spell") {
        val d = newGame()
        val you = d.activePlayer!!
        val forest = d.putPermanentOnBattlefield(you, "Forest")

        d.cast(you, "Stone Rain", forest, Color.RED)
        val trap = d.putCardInHand(you, "Cobra Trap")
        d.giveMana(you, Color.GREEN, 1)
        d.submit(freeTrap(you, trap)).error shouldNotBe null
    }
})

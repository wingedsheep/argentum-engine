package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.wwk.cards.NemesisTrap
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Nemesis Trap {4}{B}{B} — Instant — Trap.
 *
 * "If a white creature is attacking, you may pay {B}{B} rather than pay this spell's mana cost.
 *  Exile target attacking creature. Create a token that's a copy of that creature. Exile it at the
 *  beginning of the next end step."
 *
 * Pins the composition the engine has to get right: the token copies a creature the spell has
 * already exiled (last-known copiable values of the departed permanent), lands under the caster's
 * control, and the spell's delayed trigger exiles it at the next end step. Also the trap
 * condition: a white attacker unlocks {B}{B}, and the cheap cast may target a different attacker.
 */
class NemesisTrapScenarioTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(NemesisTrap))
        driver.initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 20, startingPlayer = 1)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return driver
    }

    fun cheapTrap(you: EntityId, trap: EntityId, target: EntityId) = CastSpell(
        playerId = you,
        cardId = trap,
        targets = listOf(ChosenTarget.Permanent(target)),
        useAlternativeCost = true,
        alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE,
    )

    /** The active player attacks with [names]; priority then passes to the defender. */
    fun attackWith(driver: GameTestDriver, attacker: EntityId, defender: EntityId, vararg names: String): List<EntityId> {
        val creatures = names.map { name ->
            driver.putCreatureOnBattlefield(attacker, name).also { driver.removeSummoningSickness(it) }
        }
        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(attacker, creatures, defender).error shouldBe null
        driver.passPriority(attacker)
        return creatures
    }

    fun isToken(driver: GameTestDriver, id: EntityId) = driver.state.getEntity(id)?.has<TokenComponent>() == true

    test("a white attacker unlocks {B}{B}; the attacker is exiled and you get a token copy until the end step") {
        val driver = createDriver()
        val opponent = driver.activePlayer!!
        val you = driver.getOpponent(opponent)
        attackWith(driver, opponent, you, "Savannah Lions")
        val lions = driver.findPermanent(opponent, "Savannah Lions")!!

        val trap = driver.putCardInHand(you, "Nemesis Trap")
        driver.giveMana(you, Color.BLACK, 2)
        driver.submit(cheapTrap(you, trap, lions)).error shouldBe null
        while (driver.stackSize > 0) driver.bothPass()

        driver.findPermanent(opponent, "Savannah Lions") shouldBe null
        driver.getExileCardNames(opponent) shouldContain "Savannah Lions"
        val token = driver.findPermanent(you, "Savannah Lions")
        token shouldNotBe null
        isToken(driver, token!!) shouldBe true

        driver.passPriorityUntil(Step.END)
        while (driver.stackSize > 0) driver.bothPass()

        driver.findPermanent(you, "Savannah Lions") shouldBe null
        driver.getExileCardNames(opponent) shouldContain "Savannah Lions"
    }

    test("the cheap cast may target a non-white attacker while a white creature is attacking") {
        val driver = createDriver()
        val opponent = driver.activePlayer!!
        val you = driver.getOpponent(opponent)
        attackWith(driver, opponent, you, "Savannah Lions", "Centaur Courser")
        val courser = driver.findPermanent(opponent, "Centaur Courser")!!

        val trap = driver.putCardInHand(you, "Nemesis Trap")
        driver.giveMana(you, Color.BLACK, 2)
        driver.submit(cheapTrap(you, trap, courser)).error shouldBe null
        while (driver.stackSize > 0) driver.bothPass()

        driver.findPermanent(opponent, "Centaur Courser") shouldBe null
        driver.findPermanent(opponent, "Savannah Lions") shouldNotBe null
        val token = driver.findPermanent(you, "Centaur Courser")
        token shouldNotBe null
        isToken(driver, token!!) shouldBe true
    }

    test("with no white attacker {B}{B} is refused, but the full mana cost works") {
        val driver = createDriver()
        val opponent = driver.activePlayer!!
        val you = driver.getOpponent(opponent)
        attackWith(driver, opponent, you, "Centaur Courser")
        val courser = driver.findPermanent(opponent, "Centaur Courser")!!

        val trap = driver.putCardInHand(you, "Nemesis Trap")
        driver.giveMana(you, Color.BLACK, 2)
        driver.submit(cheapTrap(you, trap, courser)).error shouldNotBe null

        driver.giveMana(you, Color.BLACK, 4)
        driver.castSpellWithTargets(you, trap, listOf(ChosenTarget.Permanent(courser))).error shouldBe null
        while (driver.stackSize > 0) driver.bothPass()

        driver.findPermanent(opponent, "Centaur Courser") shouldBe null
        driver.findPermanent(you, "Centaur Courser") shouldNotBe null
    }
})

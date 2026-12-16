package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.JudgeUnworthy
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Judge Unworthy — {1}{W} Instant (Future Sight #9).
 *
 * "Choose target attacking or blocking creature. Scry 3, then reveal the top card of your library.
 * Judge Unworthy deals damage equal to that card's mana value to that creature."
 *
 * The damage reads the card on top *after* the scry, so the scry choice decides the amount: each
 * case keeps a different card on top and checks the damage matches its mana value. Also covers the
 * targeting restriction — a creature that isn't in combat can't be chosen.
 */
class JudgeUnworthyScenarioTest : FunSpec({

    data class Board(
        val driver: GameTestDriver,
        val defender: EntityId,
        val attacker: EntityId,
        val courser: EntityId,
        val idle: EntityId,
    )

    /** An opposing Centaur Courser (3/3) attacks; a second, untapped Courser stays home. */
    fun attackingCourser(): Board {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(JudgeUnworthy))
        driver.initMirrorMatch(deck = Deck.of("Plains" to 40), startingLife = 20)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val defender = driver.activePlayer!!
        val attacker = driver.getOpponent(defender)
        val courser = driver.putCreatureOnBattlefield(attacker, "Centaur Courser")
        driver.removeSummoningSickness(courser)
        val idle = driver.putCreatureOnBattlefield(attacker, "Centaur Courser")
        driver.removeSummoningSickness(idle)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS, attacker)
        driver.declareAttackers(attacker, listOf(courser), defender).error shouldBe null
        driver.passPriority(attacker)
        return Board(driver, defender, attacker, courser, idle)
    }

    fun damageOn(driver: GameTestDriver, id: EntityId): Int =
        driver.state.getEntity(id)?.get<DamageComponent>()?.amount ?: 0

    for ((kept, expectedDamage) in listOf("Grizzly Bears" to 2, "Serra Angel" to 5, "Plains" to 0)) {
        test("scry keeps $kept on top: it is revealed and deals $expectedDamage") {
            val (driver, defender, attacker, courser, _) = attackingCourser()
            val plains = driver.putCardOnTopOfLibrary(defender, "Plains")
            val bears = driver.putCardOnTopOfLibrary(defender, "Grizzly Bears")
            val angel = driver.putCardOnTopOfLibrary(defender, "Serra Angel")
            val top3 = mapOf("Plains" to plains, "Grizzly Bears" to bears, "Serra Angel" to angel)
            val keep = top3.getValue(kept)

            val judge = driver.putCardInHand(defender, "Judge Unworthy")
            driver.giveMana(defender, Color.WHITE, 2)
            driver.castSpellWithTargets(defender, judge, listOf(ChosenTarget.Permanent(courser)))
                .error shouldBe null
            driver.bothPass()

            val scry = driver.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
            scry.playerId shouldBe defender
            scry.options shouldContainExactlyInAnyOrder listOf(plains, bears, angel)
            driver.submitCardSelection(defender, top3.values.filter { it != keep }).error shouldBe null
            driver.pendingDecision shouldBe null

            withClue("the revealed card stays on top of the library") {
                driver.state.getZone(ZoneKey(defender, Zone.LIBRARY)).first() shouldBe keep
            }
            if (expectedDamage >= 3) {
                withClue("$expectedDamage damage kills the 3/3 attacker") {
                    driver.getGraveyard(attacker) shouldContain courser
                }
            } else {
                withClue("the attacker took damage equal to the revealed card's mana value") {
                    damageOn(driver, courser) shouldBe expectedDamage
                }
            }
            driver.getGraveyard(defender) shouldContain judge
        }
    }

    test("a creature that isn't attacking or blocking can't be targeted") {
        val (driver, defender, _, _, idle) = attackingCourser()
        val judge = driver.putCardInHand(defender, "Judge Unworthy")
        driver.giveMana(defender, Color.WHITE, 2)
        driver.castSpellWithTargets(defender, judge, listOf(ChosenTarget.Permanent(idle)))
            .error shouldNotBe null
    }
})

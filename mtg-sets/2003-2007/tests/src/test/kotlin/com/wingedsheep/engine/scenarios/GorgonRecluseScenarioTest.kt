package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CombatResolutionDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.GorgonRecluse
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Gorgon Recluse (TSP #111): "Whenever this creature blocks or becomes blocked by a nonblack
 * creature, destroy that creature at end of combat. Madness {B}{B}"
 *
 * Color is checked only as blocks happen, and the delayed destruction outlives the Recluse.
 */
class GorgonRecluseScenarioTest : FunSpec({

    val inkWash = card("Ink Wash") {
        manaCost = "{B}"
        typeLine = "Instant"
        oracleText = "Target creature becomes black until end of turn."
        spell {
            val t = target(TargetFilter.Creature)
            effect = Effects.ChangeColor(t, setOf(Color.BLACK))
        }
    }

    val opponentDiscard = card("Opponent Discard") {
        manaCost = "{B}"
        typeLine = "Sorcery"
        oracleText = "Each opponent discards a card."
        spell { effect = Effects.EachOpponentDiscards(1) }
    }

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(GorgonRecluse, inkWash, opponentDiscard))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40))
        val active = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return Triple(driver, active, driver.getOpponent(active))
    }

    fun GameTestDriver.attack(attacker: EntityId, active: EntityId, defender: EntityId) {
        removeSummoningSickness(attacker)
        passPriorityUntil(Step.DECLARE_ATTACKERS)
        declareAttackers(active, listOf(attacker), defender).error shouldBe null
        passPriorityUntil(Step.DECLARE_BLOCKERS)
    }

    fun GameTestDriver.castInkWash(player: EntityId, creature: EntityId) {
        val wash = putCardInHand(player, "Ink Wash")
        giveMana(player, Color.BLACK, 1)
        castSpell(player, wash, listOf(creature)).error shouldBe null
        bothPass()
    }

    test("each nonblack blocker is destroyed at end of combat, even though the Recluse died in combat") {
        val (driver, active, defender) = setup()
        val recluse = driver.putCreatureOnBattlefield(active, "Gorgon Recluse")
        val courser = driver.putCreatureOnBattlefield(defender, "Centaur Courser")
        val force = driver.putCreatureOnBattlefield(defender, "Force of Nature")

        driver.attack(recluse, active, defender)
        driver.declareBlockers(defender, mapOf(courser to listOf(recluse), force to listOf(recluse))).error shouldBe null
        withClue("one trigger per nonblack blocker") {
            driver.state.stack.size shouldBe 2
        }

        driver.passPriorityUntil(Step.COMBAT_DAMAGE)
        if (driver.pendingDecision is CombatResolutionDecision) driver.confirmCombatDamage().error shouldBe null
        withClue("8 damage killed the Recluse; its 2 damage killed neither blocker") {
            driver.getGraveyard(active) shouldContain recluse
            driver.getCreatures(defender).toSet() shouldBe setOf(courser, force)
        }

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        driver.getCreatures(defender) shouldBe emptyList()
    }

    test("an attacker it blocked is destroyed even if it has become black since") {
        val (driver, active, defender) = setup()
        val recluse = driver.putCreatureOnBattlefield(defender, "Gorgon Recluse")
        val courser = driver.putCreatureOnBattlefield(active, "Centaur Courser")

        driver.attack(courser, active, defender)
        driver.declareBlockers(defender, mapOf(recluse to listOf(courser))).error shouldBe null
        driver.state.stack.size shouldBe 1
        driver.bothPass()
        driver.castInkWash(active, courser)

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        driver.getGraveyard(active) shouldContain courser
        driver.getCreatures(defender) shouldBe listOf(recluse)
    }

    test("a creature that is black as it blocks does not trigger it") {
        val (driver, active, defender) = setup()
        val recluse = driver.putCreatureOnBattlefield(active, "Gorgon Recluse")
        val courser = driver.putCreatureOnBattlefield(defender, "Centaur Courser")
        driver.castInkWash(active, courser)

        driver.attack(recluse, active, defender)
        driver.declareBlockers(defender, mapOf(courser to listOf(recluse))).error shouldBe null
        driver.state.stack.size shouldBe 0

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        driver.getCreatures(defender) shouldBe listOf(courser)
    }

    test("discarded on an opponent's turn, it can be cast for its madness cost") {
        val (driver, active, owner) = setup()
        driver.getHand(owner).forEach { driver.moveToGraveyard(it) }
        val recluse = driver.putCardInHand(owner, "Gorgon Recluse")

        val discard = driver.putCardInHand(active, "Opponent Discard")
        driver.giveMana(active, Color.BLACK, 1)
        driver.castSpell(active, discard).error shouldBe null
        driver.bothPass()
        if (driver.state.pendingDecision != null) driver.submitCardSelection(owner, listOf(recluse))
        driver.getExile(owner) shouldContain recluse

        driver.giveMana(owner, Color.BLACK, 2)
        driver.bothPass()
        driver.submitYesNo(owner, true)
        driver.bothPass()
        driver.getCreatures(owner) shouldBe listOf(recluse)
    }
})

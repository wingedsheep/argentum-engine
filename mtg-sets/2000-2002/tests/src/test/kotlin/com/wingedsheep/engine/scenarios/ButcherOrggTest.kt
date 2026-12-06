package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ons.cards.ShieldmageElder
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldNotBeInstanceOf

/**
 * Tests for Butcher Orgg's "divide combat damage freely" ability.
 *
 * Butcher Orgg is a 6/6 creature that can assign its combat damage divided
 * as its controller chooses among the defending player and/or any creatures
 * they control. The player gets a DistributeDecision to choose the distribution.
 */
class ButcherOrggTest : FunSpec({

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all)
        return driver
    }

    test("unblocked Butcher Orgg deals full damage to defending player") {
        val driver = createDriver()
        driver.initMirrorMatch(
            deck = Deck.of("Mountain" to 40),
            startingLife = 20
        )

        val activePlayer = driver.activePlayer!!
        val opponent = driver.getOpponent(activePlayer)

        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val orgg = driver.putCreatureOnBattlefield(activePlayer, "Butcher Orgg")
        driver.removeSummoningSickness(orgg)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(activePlayer, listOf(orgg), opponent).outcome shouldBe Outcome.Done

        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareNoBlockers(opponent)

        // No defending creatures, so no distribution decision (auto-assigns all to player)
        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        // Unblocked 6/6 deals 6 damage to opponent
        driver.assertLifeTotal(opponent, 14)
    }

    test("blocked Butcher Orgg deals excess damage to defending player") {
        val driver = createDriver()
        driver.initMirrorMatch(
            deck = Deck.of("Mountain" to 20, "Forest" to 20),
            startingLife = 20
        )

        val activePlayer = driver.activePlayer!!
        val opponent = driver.getOpponent(activePlayer)

        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val orgg = driver.putCreatureOnBattlefield(activePlayer, "Butcher Orgg")
        val blocker = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears") // 2/2
        driver.removeSummoningSickness(orgg)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(activePlayer, listOf(orgg), opponent).outcome shouldBe Outcome.Done

        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareBlockers(opponent, mapOf(blocker to listOf(orgg))).outcome shouldBe Outcome.Done

        // Pass priority to reach combat damage step (where the distribution decision is created)
        driver.passPriorityUntil(Step.COMBAT_DAMAGE)

        // Submit damage distribution: 2 to blocker (lethal), 4 to player
        val decision = driver.pendingDecision as DistributeDecision
        driver.submitDecision(
            activePlayer,
            DistributionResponse(decision.id, mapOf(blocker to 2, opponent to 4))
        )

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        // 2/2 blocker should be dead (received 2 lethal damage)
        driver.findPermanent(opponent, "Grizzly Bears") shouldBe null
        driver.getGraveyardCardNames(opponent) shouldContain "Grizzly Bears"

        // Remaining 4 damage goes to defending player (6 - 2 = 4)
        driver.assertLifeTotal(opponent, 16)

        // Butcher Orgg takes 2 damage from blocker but survives (6 toughness)
        driver.findPermanent(activePlayer, "Butcher Orgg") shouldNotBe null
    }

    test("blocked by multiple creatures, excess goes to player") {
        val driver = createDriver()
        driver.initMirrorMatch(
            deck = Deck.of("Mountain" to 20, "Forest" to 20),
            startingLife = 20
        )

        val activePlayer = driver.activePlayer!!
        val opponent = driver.getOpponent(activePlayer)

        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val orgg = driver.putCreatureOnBattlefield(activePlayer, "Butcher Orgg")
        val blocker1 = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")  // 2/2
        val blocker2 = driver.putCreatureOnBattlefield(opponent, "Test Goblin Scout")   // 2/1
        driver.removeSummoningSickness(orgg)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(activePlayer, listOf(orgg), opponent).outcome shouldBe Outcome.Done

        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareBlockers(opponent, mapOf(
            blocker1 to listOf(orgg),
            blocker2 to listOf(orgg)
        ))

        // Butcher Orgg divides its damage freely (DistributeDecision); damage-assignment order is
        // no longer a separate pre-step. Pass priority to reach the combat damage step.
        driver.passPriorityUntil(Step.COMBAT_DAMAGE)

        // Submit damage distribution: 2 to bears (lethal), 1 to goblin (lethal), 3 to player
        val distributeDecision = driver.pendingDecision as DistributeDecision
        driver.submitDecision(
            activePlayer,
            DistributionResponse(distributeDecision.id, mapOf(blocker1 to 2, blocker2 to 1, opponent to 3))
        )

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        // Both blockers should be dead
        driver.findPermanent(opponent, "Grizzly Bears") shouldBe null
        driver.findPermanent(opponent, "Test Goblin Scout") shouldBe null

        // Remaining damage to player: 6 - 2 (bears lethal) - 1 (goblin lethal) = 3
        driver.assertLifeTotal(opponent, 17)
    }

    test("blocked with no excess - all damage to blocker, none to player") {
        val driver = createDriver()
        driver.initMirrorMatch(
            deck = Deck.of("Mountain" to 20, "Forest" to 20),
            startingLife = 20
        )

        val activePlayer = driver.activePlayer!!
        val opponent = driver.getOpponent(activePlayer)

        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val orgg = driver.putCreatureOnBattlefield(activePlayer, "Butcher Orgg")
        val bigBlocker = driver.putCreatureOnBattlefield(opponent, "Force of Nature") // 5/5
        driver.removeSummoningSickness(orgg)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(activePlayer, listOf(orgg), opponent).outcome shouldBe Outcome.Done

        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareBlockers(opponent, mapOf(bigBlocker to listOf(orgg))).outcome shouldBe Outcome.Done

        // Pass priority to reach combat damage step
        driver.passPriorityUntil(Step.COMBAT_DAMAGE)

        // Submit damage distribution: 5 to big blocker (lethal), 1 to player
        val decision = driver.pendingDecision as DistributeDecision
        driver.submitDecision(
            activePlayer,
            DistributionResponse(decision.id, mapOf(bigBlocker to 5, opponent to 1))
        )

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        // 5/5 blocker needs 5 lethal damage; Orgg only has 6 power, so 1 excess to player
        driver.assertLifeTotal(opponent, 19)
    }

    test("blockers still deal damage back to Butcher Orgg") {
        val driver = createDriver()
        driver.initMirrorMatch(
            deck = Deck.of("Mountain" to 20, "Forest" to 20),
            startingLife = 20
        )

        val activePlayer = driver.activePlayer!!
        val opponent = driver.getOpponent(activePlayer)

        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val orgg = driver.putCreatureOnBattlefield(activePlayer, "Butcher Orgg")
        val blocker = driver.putCreatureOnBattlefield(opponent, "Centaur Courser") // 3/3
        driver.removeSummoningSickness(orgg)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(activePlayer, listOf(orgg), opponent).outcome shouldBe Outcome.Done

        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareBlockers(opponent, mapOf(blocker to listOf(orgg))).outcome shouldBe Outcome.Done

        // Pass priority to reach combat damage step
        driver.passPriorityUntil(Step.COMBAT_DAMAGE)

        // Submit damage distribution: 3 to blocker (lethal), 3 to player
        val decision = driver.pendingDecision as DistributeDecision
        driver.submitDecision(
            activePlayer,
            DistributionResponse(decision.id, mapOf(blocker to 3, opponent to 3))
        )

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        // 3/3 blocker dies (3 lethal), remaining 3 to player
        driver.findPermanent(opponent, "Centaur Courser") shouldBe null
        driver.assertLifeTotal(opponent, 17)

        // Butcher Orgg survives with 3 damage marked (6 toughness - 3 damage)
        driver.findPermanent(activePlayer, "Butcher Orgg") shouldNotBe null
    }

    test("damage prevention skips distribute decision - Shieldmage Elder prevents all damage") {
        val driver = createDriver()
        driver.initMirrorMatch(
            deck = Deck.of("Mountain" to 20, "Plains" to 20),
            startingLife = 20
        )

        val activePlayer = driver.activePlayer!!
        val opponent = driver.getOpponent(activePlayer)

        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val orgg = driver.putCreatureOnBattlefield(activePlayer, "Butcher Orgg")
        driver.removeSummoningSickness(orgg)

        // Opponent has Shieldmage Elder + another Cleric to tap
        val elder = driver.putCreatureOnBattlefield(opponent, "Shieldmage Elder")
        val cleric = driver.putCreatureOnBattlefield(opponent, "Test Cleric")
        // Also give opponent a creature that could be a damage target
        val bear = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(activePlayer, listOf(orgg), opponent).outcome shouldBe Outcome.Done

        // After declaring attackers, active player passes priority; opponent activates Shieldmage Elder
        driver.passPriority(activePlayer)

        val clericAbilityId = ShieldmageElder.activatedAbilities[0].id
        val activateResult = driver.submit(
            ActivateAbility(
                playerId = opponent,
                sourceId = elder,
                abilityId = clericAbilityId,
                targets = listOf(ChosenTarget.Permanent(orgg)),
                costPayment = AdditionalCostPayment(
                    tappedPermanents = listOf(elder, cleric)
                )
            )
        )
        activateResult.outcome shouldBe Outcome.Done

        // Resolve the ability
        driver.bothPass()

        // Both pass again to move past declare attackers
        driver.bothPass()

        // No blocks
        driver.declareNoBlockers(opponent)

        // Move through combat damage - should NOT get a DistributeDecision
        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        // Butcher Orgg's damage was fully prevented — no damage dealt
        driver.assertLifeTotal(opponent, 20)
        driver.findPermanent(opponent, "Grizzly Bears") shouldNotBe null
    }

    test("damage prevention skips distribute decision when blocked") {
        val driver = createDriver()
        driver.initMirrorMatch(
            deck = Deck.of("Mountain" to 20, "Plains" to 20),
            startingLife = 20
        )

        val activePlayer = driver.activePlayer!!
        val opponent = driver.getOpponent(activePlayer)

        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val orgg = driver.putCreatureOnBattlefield(activePlayer, "Butcher Orgg")
        driver.removeSummoningSickness(orgg)

        val elder = driver.putCreatureOnBattlefield(opponent, "Shieldmage Elder")
        val cleric = driver.putCreatureOnBattlefield(opponent, "Test Cleric")
        val blocker = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(activePlayer, listOf(orgg), opponent).outcome shouldBe Outcome.Done

        // Opponent activates Shieldmage Elder to prevent Butcher Orgg's damage
        driver.passPriority(activePlayer)

        val clericAbilityId = ShieldmageElder.activatedAbilities[0].id
        driver.submit(
            ActivateAbility(
                playerId = opponent,
                sourceId = elder,
                abilityId = clericAbilityId,
                targets = listOf(ChosenTarget.Permanent(orgg)),
                costPayment = AdditionalCostPayment(
                    tappedPermanents = listOf(elder, cleric)
                )
            )
        ).outcome shouldBe Outcome.Done

        // Resolve the ability
        driver.bothPass()
        // Both pass to move past declare attackers
        driver.bothPass()

        // Opponent blocks with Grizzly Bears
        driver.declareBlockers(opponent, mapOf(blocker to listOf(orgg))).outcome shouldBe Outcome.Done

        // Move through combat damage - should NOT get a DistributeDecision
        // because Butcher Orgg's damage is fully prevented
        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        // Opponent's life untouched
        driver.assertLifeTotal(opponent, 20)
        // Grizzly Bears survives (Butcher Orgg dealt 0 damage)
        driver.findPermanent(opponent, "Grizzly Bears") shouldNotBe null
        // Butcher Orgg takes 2 damage from blocker but survives
        driver.findPermanent(activePlayer, "Butcher Orgg") shouldNotBe null
    }

    test("blocked Butcher Orgg can assign its damage to a creature that did not block it") {
        val driver = createDriver()
        driver.initMirrorMatch(
            deck = Deck.of("Mountain" to 20, "Forest" to 20),
            startingLife = 20
        )

        val activePlayer = driver.activePlayer!!
        val opponent = driver.getOpponent(activePlayer)

        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val orgg = driver.putCreatureOnBattlefield(activePlayer, "Butcher Orgg")
        val blocker = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")       // 2/2 — blocks
        val bystander = driver.putCreatureOnBattlefield(opponent, "Centaur Courser")   // 3/3 — never blocks
        driver.removeSummoningSickness(orgg)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(activePlayer, listOf(orgg), opponent).outcome shouldBe Outcome.Done

        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareBlockers(opponent, mapOf(blocker to listOf(orgg))).outcome shouldBe Outcome.Done

        driver.passPriorityUntil(Step.COMBAT_DAMAGE)

        // The non-blocking creature is a legal damage target even though it never blocked.
        val decision = driver.pendingDecision as DistributeDecision
        decision.targets shouldContain bystander

        // Divide freely: lethal to the NON-blocking Centaur Courser, nothing to the actual
        // blocker, the rest to the defending player.
        driver.submitDecision(
            activePlayer,
            DistributionResponse(decision.id, mapOf(bystander to 3, opponent to 3))
        ).outcome shouldBe Outcome.Done

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        // The creature that never blocked took the lethal damage and died.
        driver.findPermanent(opponent, "Centaur Courser") shouldBe null
        driver.getGraveyardCardNames(opponent) shouldContain "Centaur Courser"

        // The actual blocker was assigned 0 and survives.
        driver.findPermanent(opponent, "Grizzly Bears") shouldNotBe null

        // Remaining 3 damage went to the defending player.
        driver.assertLifeTotal(opponent, 17)

        // Butcher Orgg still took 2 from its blocker but survives.
        driver.findPermanent(activePlayer, "Butcher Orgg") shouldNotBe null
    }

    test("blocked Butcher Orgg deals no damage when its only blocker is removed before combat damage") {
        val driver = createDriver()
        driver.initMirrorMatch(
            deck = Deck.of("Mountain" to 40),
            startingLife = 20
        )

        val activePlayer = driver.activePlayer!!
        val opponent = driver.getOpponent(activePlayer)

        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val orgg = driver.putCreatureOnBattlefield(activePlayer, "Butcher Orgg")
        driver.putLandOnBattlefield(activePlayer, "Mountain")          // mana for the removal spell
        val bolt = driver.putCardInHand(activePlayer, "Lightning Bolt")
        driver.removeSummoningSickness(orgg)

        val blocker = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")       // 2/2 — the sole blocker
        driver.putCreatureOnBattlefield(opponent, "Centaur Courser")                   // 3/3 — could be a target

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(activePlayer, listOf(orgg), opponent).outcome shouldBe Outcome.Done

        driver.passPriorityUntil(Step.DECLARE_BLOCKERS)
        driver.declareBlockers(opponent, mapOf(blocker to listOf(orgg))).outcome shouldBe Outcome.Done

        // Remove the only creature blocking Butcher Orgg before the combat damage step. The
        // defending player holds priority right after declaring blockers, so pass it to the
        // attacker, who burns the blocker down.
        driver.passPriority(opponent)
        driver.castSpell(activePlayer, bolt, listOf(blocker)).outcome shouldBe Outcome.Done
        driver.bothPass()  // resolve Lightning Bolt
        driver.findPermanent(opponent, "Grizzly Bears") shouldBe null

        driver.passPriorityUntil(Step.COMBAT_DAMAGE)

        // Butcher Orgg is still "blocked" but has no creature blocking it and no trample, so per
        // CR 509.1h / 510.1c it assigns no combat damage at all — the divide-freely ability does
        // NOT let it redirect its damage to the surviving Centaur Courser or the player.
        (driver.pendingDecision is DistributeDecision) shouldBe false

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        driver.assertLifeTotal(opponent, 20)                                 // player untouched
        driver.findPermanent(opponent, "Centaur Courser") shouldNotBe null   // bystander untouched
        driver.findPermanent(activePlayer, "Butcher Orgg") shouldNotBe null  // Orgg took no blocker damage either
    }
})

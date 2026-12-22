package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.CombatResolutionDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.m15.cards.BurningAnger
import com.wingedsheep.mtg.sets.definitions.ons.cards.Annex
import com.wingedsheep.mtg.sets.definitions.tsp.cards.ManaSkimmer
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Mana Skimmer (TSP #117): "Whenever this creature deals damage to a player, tap target land that
 * player controls. That land doesn't untap during its controller's next untap step."
 *
 * Covers whose lands are legal targets, noncombat damage to its own controller, and the untap
 * lock's timing (already tapped land, land that changes controllers).
 */
class ManaSkimmerScenarioTest : FunSpec({

    val burningAngerAbility = (BurningAnger.staticAbilities.single() as GrantActivatedAbility).ability.id

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(ManaSkimmer, BurningAnger, Annex))
        return driver
    }

    fun GameTestDriver.readySkimmer(player: EntityId): EntityId {
        val skimmer = putCreatureOnBattlefield(player, "Mana Skimmer")
        removeSummoningSickness(skimmer)
        return skimmer
    }

    /** Attack [defender] unblocked and stop on the trigger's target choice. */
    fun GameTestDriver.connectWith(skimmer: EntityId, player: EntityId, defender: EntityId) {
        passPriorityUntil(Step.DECLARE_ATTACKERS, player)
        declareAttackers(player, listOf(skimmer), defender).error shouldBe null
        passPriorityUntil(Step.COMBAT_DAMAGE, player)
        if (pendingDecision is CombatResolutionDecision) confirmCombatDamage()
        getLifeTotal(defender) shouldBe 18
    }

    fun GameTestDriver.targetLand(player: EntityId, land: EntityId, legal: Set<EntityId>) {
        val decision = pendingDecision as ChooseTargetsDecision
        withClue("only the damaged player's lands are legal targets") {
            decision.legalTargets[0]!!.toSet() shouldBe legal
        }
        submitTargetSelection(player, listOf(land)).error shouldBe null
        while (state.stack.isNotEmpty()) passPriority(state.priorityPlayerId!!).error shouldBe null
    }

    /** Advance to [player]'s next upkeep, leaving the current turn's upkeep first if in it. */
    fun GameTestDriver.toNextUpkeepOf(player: EntityId) {
        if (state.step == Step.UPKEEP) passPriorityUntil(Step.PRECOMBAT_MAIN)
        passPriorityUntil(Step.UPKEEP, player)
    }

    test("combat damage taps a land of the damaged player only, and it stays tapped for one untap step") {
        val driver = createDriver()
        val (me, second, third) = driver.initMultiplayer(List(3) { Deck.of("Island" to 40) })
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN, me)
        val skimmer = driver.readySkimmer(me)
        driver.putLandOnBattlefield(me, "Swamp")
        driver.putLandOnBattlefield(second, "Forest")
        val land = driver.putLandOnBattlefield(third, "Forest")
        val otherLand = driver.putLandOnBattlefield(third, "Mountain")

        driver.connectWith(skimmer, me, third)
        driver.targetLand(me, land, setOf(land, otherLand))
        driver.isTapped(land) shouldBe true
        driver.isTapped(otherLand) shouldBe false

        driver.toNextUpkeepOf(third)
        withClue("the land's controller had their untap step") {
            driver.isTapped(land) shouldBe true
        }

        driver.toNextUpkeepOf(third)
        withClue("the lock covers only one untap step") {
            driver.isTapped(land) shouldBe false
        }
    }

    test("an already tapped land can be chosen and still doesn't untap") {
        val driver = createDriver()
        driver.initMirrorMatch(deck = Deck.of("Island" to 40))
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val skimmer = driver.readySkimmer(me)
        val land = driver.putLandOnBattlefield(opponent, "Forest")
        val otherLand = driver.putLandOnBattlefield(opponent, "Mountain")
        driver.tapPermanent(land)
        driver.tapPermanent(otherLand)

        driver.connectWith(skimmer, me, opponent)
        driver.targetLand(me, land, setOf(land, otherLand))

        driver.toNextUpkeepOf(opponent)
        driver.isTapped(land) shouldBe true
        driver.isTapped(otherLand) shouldBe false
    }

    test("noncombat damage to its own controller locks one of that player's lands") {
        val driver = createDriver()
        driver.initMirrorMatch(deck = Deck.of("Island" to 40))
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val skimmer = driver.readySkimmer(me)
        val land = driver.putLandOnBattlefield(me, "Swamp")
        val otherLand = driver.putLandOnBattlefield(me, "Mountain")
        driver.putLandOnBattlefield(opponent, "Forest")

        val anger = driver.putCardInHand(me, "Burning Anger")
        driver.giveMana(me, Color.RED, 5)
        driver.castSpell(me, anger, listOf(skimmer)).error shouldBe null
        driver.bothPass()

        driver.submitSuccess(
            ActivateAbility(
                playerId = me,
                sourceId = skimmer,
                abilityId = burningAngerAbility,
                targets = listOf(ChosenTarget.Player(me)),
            )
        )
        driver.bothPass()
        driver.getLifeTotal(me) shouldBe 18

        driver.targetLand(me, land, setOf(land, otherLand))
        driver.isTapped(land) shouldBe true

        driver.toNextUpkeepOf(me)
        withClue("the opponent's untap step in between doesn't use up the lock") {
            driver.isTapped(land) shouldBe true
        }
        driver.toNextUpkeepOf(me)
        driver.isTapped(land) shouldBe false
    }

    test("if the land changes controllers, it skips its new controller's next untap step") {
        val driver = createDriver()
        driver.initMirrorMatch(deck = Deck.of("Island" to 40))
        val me = driver.activePlayer!!
        val opponent = driver.getOpponent(me)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val skimmer = driver.readySkimmer(me)
        val land = driver.putLandOnBattlefield(opponent, "Forest")
        val otherLand = driver.putLandOnBattlefield(opponent, "Mountain")

        driver.connectWith(skimmer, me, opponent)
        driver.targetLand(me, land, setOf(land, otherLand))

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN, me)
        val annex = driver.putCardInHand(me, "Annex")
        driver.giveMana(me, Color.BLUE, 4)
        driver.castSpell(me, annex, listOf(land)).error shouldBe null
        driver.bothPass()
        driver.state.projectedState.getController(land) shouldBe me

        driver.toNextUpkeepOf(me)
        withClue("the old controller's untap step came and went without using up the lock") {
            driver.isTapped(land) shouldBe true
        }
        driver.toNextUpkeepOf(me)
        driver.isTapped(land) shouldBe false
    }
})

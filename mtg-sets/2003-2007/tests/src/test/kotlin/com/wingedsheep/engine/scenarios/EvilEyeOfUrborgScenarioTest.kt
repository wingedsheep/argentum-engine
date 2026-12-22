package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.DeclareAttackers
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.lrw.cards.AmoeboidChangeling
import com.wingedsheep.mtg.sets.definitions.tsp.cards.EvilEyeOfUrborg
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * Evil Eye of Urborg (TSP #107): "Non-Eye creatures you control can't attack. Whenever this
 * creature becomes blocked by a creature, destroy that creature."
 *
 * Whether a creature is an Eye is read off its current types, and the block trigger fires once per
 * blocking creature.
 */
class EvilEyeOfUrborgScenarioTest : FunSpec({

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(EvilEyeOfUrborg, AmoeboidChangeling))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40))
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return Triple(driver, me, driver.getOpponent(me))
    }

    fun GameTestDriver.ready(player: EntityId, name: String): EntityId =
        putCreatureOnBattlefield(player, name).also { removeSummoningSickness(it) }

    /** [ability] 0 gives the target every creature type; 1 takes them all away. */
    fun GameTestDriver.useChangeling(player: EntityId, changeling: EntityId, ability: Int, target: EntityId) {
        submitSuccess(
            ActivateAbility(
                playerId = player,
                sourceId = changeling,
                abilityId = AmoeboidChangeling.activatedAbilities[ability].id,
                targets = listOf(ChosenTarget.Permanent(target))
            )
        )
        bothPass()
    }

    test("your non-Eye creatures can't attack, but the Eye can") {
        val (driver, me, opponent) = setup()
        val eye = driver.ready(me, "Evil Eye of Urborg")
        val bears = driver.ready(me, "Grizzly Bears")

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.submitExpectFailure(DeclareAttackers(me, mapOf(eye to opponent, bears to opponent)))
        driver.declareAttackers(me, listOf(eye), opponent).error shouldBe null
    }

    test("an opponent's non-Eye creatures are free to attack") {
        val (driver, me, opponent) = setup()
        driver.putCreatureOnBattlefield(opponent, "Evil Eye of Urborg")
        val bears = driver.ready(me, "Grizzly Bears")

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(me, listOf(bears), opponent).error shouldBe null
    }

    test("a creature that gains the Eye type can attack") {
        val (driver, me, opponent) = setup()
        val eye = driver.ready(me, "Evil Eye of Urborg")
        val bears = driver.ready(me, "Grizzly Bears")
        val changeling = driver.ready(me, "Amoeboid Changeling")
        driver.useChangeling(me, changeling, ability = 0, target = bears)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(me, listOf(eye, bears), opponent).error shouldBe null
    }

    test("Evil Eye itself can't attack once it is no longer an Eye") {
        val (driver, me, opponent) = setup()
        val eye = driver.ready(me, "Evil Eye of Urborg")
        val changeling = driver.ready(me, "Amoeboid Changeling")
        driver.useChangeling(me, changeling, ability = 1, target = eye)

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.submitExpectFailure(DeclareAttackers(me, mapOf(eye to opponent)))
    }

    test("each blocker is destroyed by its own trigger before combat damage") {
        val (driver, me, opponent) = setup()
        val eye = driver.ready(me, "Evil Eye of Urborg")
        val bears = driver.putCreatureOnBattlefield(opponent, "Grizzly Bears")
        val giant = driver.putCreatureOnBattlefield(opponent, "Hill Giant")
        driver.putCreatureOnBattlefield(opponent, "Savannah Lions")

        driver.passPriorityUntil(Step.DECLARE_ATTACKERS)
        driver.declareAttackers(me, listOf(eye), opponent).error shouldBe null
        driver.bothPass()
        driver.declareBlockers(opponent, mapOf(bears to listOf(eye), giant to listOf(eye))).error shouldBe null

        driver.stackSize shouldBe 2
        driver.bothPass()
        withClue("one trigger destroys only its own blocker") {
            driver.getGraveyardCardNames(opponent).size shouldBe 1
        }
        driver.bothPass()
        withClue("the creature that didn't block is untouched") {
            driver.getGraveyardCardNames(opponent) shouldContainExactlyInAnyOrder listOf("Grizzly Bears", "Hill Giant")
        }

        driver.passPriorityUntil(Step.POSTCOMBAT_MAIN)
        withClue("the blockers died before dealing damage, and the Eye stays blocked") {
            driver.findPermanent(me, "Evil Eye of Urborg") shouldBe eye
            driver.getLifeTotal(opponent) shouldBe 20
        }
    }
})

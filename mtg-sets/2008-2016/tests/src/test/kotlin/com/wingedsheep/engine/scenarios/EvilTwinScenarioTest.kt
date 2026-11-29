package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.isd.cards.EvilTwin
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Evil Twin (ISD #212) — "You may have this creature enter as a copy of any creature on the
 * battlefield, except it has '{U}{B}, {T}: Destroy target creature with the same name as this
 * creature.'"
 *
 * Pins that "the same name as this creature" reads the copy's name (the copied creature's), not
 * "Evil Twin", both when the target is offered and when the ability resolves.
 */
class EvilTwinScenarioTest : FunSpec({
    fun driver() = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(EvilTwin))
        it.initMirrorMatch(Deck.of("Island" to 40), skipMulligans = true, startingPlayer = 0)
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.castTwin(copyOf: EntityId): EntityId {
        val id = putCardInHand(player1, "Evil Twin")
        giveMana(player1, Color.BLUE, 2)
        giveMana(player1, Color.BLACK, 2)
        castSpell(player1, id).error shouldBe null
        bothPass()
        state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        submitCardSelection(player1, listOf(copyOf)).error shouldBe null
        removeSummoningSickness(id)
        return id
    }

    fun GameTestDriver.destroyAbility(id: EntityId): AbilityId =
        state.getEntity(id)!!.get<CardComponent>()!!.copyActivatedAbilities.single().id

    fun GameTestDriver.offeredTargets(id: EntityId): List<EntityId> {
        val ability = destroyAbility(id)
        val action = legalActions(player1).single { (it.action as? ActivateAbility)?.abilityId == ability }
        return action.targetRequirements?.firstOrNull()?.validTargets ?: action.validTargets.orEmpty()
    }

    test("copying Grizzly Bears offers only same-named creatures and destroys the chosen one") {
        val d = driver()
        val bears = d.putPermanentOnBattlefield(d.player2, "Grizzly Bears")
        val courser = d.putPermanentOnBattlefield(d.player2, "Centaur Courser")
        val twin = d.castTwin(bears)
        d.state.getEntity(twin)!!.get<CardComponent>()!!.name shouldBe "Grizzly Bears"

        d.giveMana(d.player1, Color.BLUE, 1)
        d.giveMana(d.player1, Color.BLACK, 1)
        // The Twin is itself named Grizzly Bears, so it is a legal target too; the Courser is not.
        d.offeredTargets(twin) shouldContainExactlyInAnyOrder listOf(bears, twin)

        d.submit(
            ActivateAbility(d.player1, twin, d.destroyAbility(twin), targets = listOf(ChosenTarget.Permanent(bears)))
        ).error shouldBe null
        d.bothPass()

        d.getGraveyardCardNames(d.player2) shouldContain "Grizzly Bears"
        d.state.getBattlefield() shouldNotContain bears
        d.state.getBattlefield() shouldContain courser
        d.isTapped(twin) shouldBe true
    }

    test("a differently named creature can't be targeted") {
        val d = driver()
        val bears = d.putPermanentOnBattlefield(d.player2, "Grizzly Bears")
        val courser = d.putPermanentOnBattlefield(d.player2, "Centaur Courser")
        val twin = d.castTwin(courser)

        d.giveMana(d.player1, Color.BLUE, 1)
        d.giveMana(d.player1, Color.BLACK, 1)
        d.offeredTargets(twin) shouldNotContain bears
        d.submit(
            ActivateAbility(d.player1, twin, d.destroyAbility(twin), targets = listOf(ChosenTarget.Permanent(bears)))
        ).error shouldNotBe null
    }
})

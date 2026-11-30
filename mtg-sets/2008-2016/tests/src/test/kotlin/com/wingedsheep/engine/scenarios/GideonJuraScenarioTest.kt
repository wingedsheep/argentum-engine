package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.roe.cards.GideonJura
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Gideon Jura (ROE #21) — "+2: During target opponent's next turn, creatures that player controls
 * attack Gideon Jura if able." and "−2: Destroy target tapped creature."
 *
 * Rulings (2010-06-15): the +2 applies during each combat of that player's next turn, doesn't lock
 * in its creatures, and a creature that can't attack Gideon (he's gone) may attack anyone or nothing.
 */
class GideonJuraScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + GideonJura)
        d.initMirrorMatch(deck = Deck.of("Plains" to 40), skipMulligans = true)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.ready(owner: EntityId): EntityId =
        putCreatureOnBattlefield(owner, "Grizzly Bears").also { removeSummoningSickness(it) }

    fun GameTestDriver.gideon(): EntityId = putPermanentOnBattlefield(player1, "Gideon Jura").also { id ->
        replaceState(state.updateEntity(id) { it.with(CountersComponent().withAdded(CounterType.LOYALTY, 6)) })
    }

    fun GameTestDriver.loyalty(id: EntityId): Int =
        state.getEntity(id)!!.get<CountersComponent>()!!.getCount(CounterType.LOYALTY)

    fun GameTestDriver.activate(gideon: EntityId, index: Int, target: ChosenTarget) {
        val ability = cardRegistry.requireCard("Gideon Jura").script.activatedAbilities[index]
        submit(ActivateAbility(player1, gideon, ability.id, targets = listOf(target))).error shouldBe null
        bothPass()
    }

    test("+2: on the opponent's next turn their creatures, even one gained later, must attack Gideon") {
        val d = driver()
        val gideon = d.gideon()
        val bear = d.ready(d.player2)
        d.activate(gideon, 0, ChosenTarget.Player(d.player2))
        d.loyalty(gideon) shouldBe 8

        d.passPriorityUntil(Step.PRECOMBAT_MAIN, d.player2)
        val later = d.ready(d.player2)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS, d.player2)

        d.declareAttackers(d.player2, emptyMap()).error shouldNotBe null
        d.declareAttackers(d.player2, mapOf(bear to d.player1, later to gideon)).error shouldNotBe null
        d.declareAttackers(d.player2, mapOf(bear to gideon, later to gideon)).error shouldBe null
    }

    test("+2: no requirement once the opponent's turn is over") {
        val d = driver()
        val gideon = d.gideon()
        val bear = d.ready(d.player2)
        d.activate(gideon, 0, ChosenTarget.Player(d.player2))

        d.passPriorityUntil(Step.DECLARE_ATTACKERS, d.player2)
        d.declareAttackers(d.player2, mapOf(bear to gideon)).error shouldBe null
        d.passPriorityUntil(Step.UPKEEP, d.player1)
        d.passPriorityUntil(Step.DECLARE_ATTACKERS, d.player2)
        d.declareAttackers(d.player2, emptyMap()).error shouldBe null
    }

    test("−2 destroys target tapped creature") {
        val d = driver()
        val gideon = d.gideon()
        val bear = d.ready(d.player2)
        d.tapPermanent(bear)
        d.activate(gideon, 1, ChosenTarget.Permanent(bear))

        d.loyalty(gideon) shouldBe 4
        d.state.getZone(ZoneKey(d.player2, Zone.GRAVEYARD)) shouldContain bear
    }
})

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ala.cards.SarkhanVol
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class SarkhanVolScenarioTest : FunSpec({
    fun driver(): GameTestDriver = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(SarkhanVol))
        it.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }
    fun putSarkhan(d: GameTestDriver, player: EntityId, loyalty: Int = 4): EntityId =
        d.putPermanentOnBattlefield(player, "Sarkhan Vol").also {
            d.addComponent(it, CountersComponent(mapOf(CounterType.LOYALTY to loyalty)))
        }
    fun loyalty(d: GameTestDriver, id: EntityId) =
        d.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.LOYALTY) ?: 0
    val abilities = SarkhanVol.script.activatedAbilities

    test("plus one pumps and hastes only the creatures you control until end of turn") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val sarkhan = putSarkhan(d, me)
        val mine = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        val theirs = d.putCreatureOnBattlefield(opp, "Grizzly Bears")

        d.submitSuccess(ActivateAbility(me, sarkhan, abilities[0].id))
        loyalty(d, sarkhan) shouldBe 5
        d.bothPass()

        val projected = d.state.projectedState
        projected.getPower(mine) shouldBe 3
        projected.getToughness(mine) shouldBe 3
        projected.hasKeyword(mine, Keyword.HASTE) shouldBe true
        projected.getPower(theirs) shouldBe 2
        projected.hasKeyword(theirs, Keyword.HASTE) shouldBe false

        d.passPriorityUntil(Step.UPKEEP, maxPasses = 200)
        d.state.projectedState.getPower(mine) shouldBe 2
        d.state.projectedState.hasKeyword(mine, Keyword.HASTE) shouldBe false
    }

    test("minus two steals, untaps and hastes a creature until end of turn") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val sarkhan = putSarkhan(d, me)
        val bear = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        d.tapPermanent(bear)

        d.submitSuccess(ActivateAbility(me, sarkhan, abilities[1].id,
            targets = listOf(ChosenTarget.Permanent(bear))))
        loyalty(d, sarkhan) shouldBe 2
        d.bothPass()

        d.state.projectedState.getController(bear) shouldBe me
        d.isTapped(bear) shouldBe false
        d.state.projectedState.hasKeyword(bear, Keyword.HASTE) shouldBe true

        // Control returns at end of turn.
        d.passPriorityUntil(Step.UPKEEP, maxPasses = 200)
        d.state.projectedState.getController(bear) shouldBe opp
    }

    test("minus six creates five 4/4 red flying Dragon tokens") {
        val d = driver()
        val me = d.activePlayer!!
        val sarkhan = putSarkhan(d, me, loyalty = 7)

        d.submitSuccess(ActivateAbility(me, sarkhan, abilities[2].id))
        loyalty(d, sarkhan) shouldBe 1
        d.bothPass()

        val dragons = d.getCreatures(me).filter { d.state.projectedState.getSubtypes(it).contains("Dragon") }
        dragons.size shouldBe 5
        dragons.forEach {
            d.state.projectedState.getPower(it) shouldBe 4
            d.state.projectedState.getToughness(it) shouldBe 4
            d.state.projectedState.hasKeyword(it, Keyword.FLYING) shouldBe true
            d.state.projectedState.getColors(it).contains("RED") shouldBe true
        }
    }
})

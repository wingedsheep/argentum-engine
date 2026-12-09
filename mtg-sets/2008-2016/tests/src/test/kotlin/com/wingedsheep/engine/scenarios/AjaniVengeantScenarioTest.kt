package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.ala.cards.AjaniVengeant
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class AjaniVengeantScenarioTest : FunSpec({
    fun driver(): GameTestDriver = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(AjaniVengeant))
        it.initMirrorMatch(deck = Deck.of("Mountain" to 40), startingLife = 20)
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }
    fun putAjani(d: GameTestDriver, player: EntityId, loyalty: Int = 3): EntityId =
        d.putPermanentOnBattlefield(player, "Ajani Vengeant").also {
            d.addComponent(it, CountersComponent(mapOf(CounterType.LOYALTY to loyalty)))
        }
    fun loyalty(d: GameTestDriver, id: EntityId) =
        d.state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.LOYALTY) ?: 0
    val abilities = AjaniVengeant.script.activatedAbilities

    test("plus one keeps the target from untapping during only its controller's next untap step") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val ajani = putAjani(d, me)
        val land = d.putLandOnBattlefield(opp, "Mountain")
        d.tapPermanent(land)

        d.submitSuccess(ActivateAbility(me, ajani, abilities[0].id,
            targets = listOf(ChosenTarget.Permanent(land))))
        loyalty(d, ajani) shouldBe 4
        d.bothPass()

        // Opponent's untap step: the land stays tapped.
        d.passPriorityUntil(Step.UPKEEP, maxPasses = 200)
        d.activePlayer shouldBe opp
        d.isTapped(land) shouldBe true

        // The effect is spent; the land untaps during the opponent's following untap step.
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, maxPasses = 200)
        d.passPriorityUntil(Step.UPKEEP, maxPasses = 200)
        d.activePlayer shouldBe me
        d.passPriorityUntil(Step.PRECOMBAT_MAIN, maxPasses = 200)
        d.passPriorityUntil(Step.UPKEEP, maxPasses = 200)
        d.activePlayer shouldBe opp
        d.isTapped(land) shouldBe false
    }

    test("minus two deals 3 damage to any target and its controller gains 3 life") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val ajani = putAjani(d, me)

        d.submitSuccess(ActivateAbility(me, ajani, abilities[1].id,
            targets = listOf(ChosenTarget.Player(opp))))
        loyalty(d, ajani) shouldBe 1
        d.bothPass()

        d.getLifeTotal(opp) shouldBe 17
        d.getLifeTotal(me) shouldBe 23
    }

    test("minus seven destroys only the lands the target player controls") {
        val d = driver()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        val ajani = putAjani(d, me, loyalty = 8)
        val mine = d.putLandOnBattlefield(me, "Mountain")
        val theirs = listOf(d.putLandOnBattlefield(opp, "Mountain"), d.putLandOnBattlefield(opp, "Mountain"))
        val theirBear = d.putPermanentOnBattlefield(opp, "Grizzly Bears")

        d.submitSuccess(ActivateAbility(me, ajani, abilities[2].id,
            targets = listOf(ChosenTarget.Player(opp))))
        loyalty(d, ajani) shouldBe 1
        d.bothPass()

        theirs.forEach { d.getGraveyard(opp).contains(it) shouldBe true }
        d.getGraveyard(opp).contains(theirBear) shouldBe false
        d.getGraveyard(me).contains(mine) shouldBe false
    }
})

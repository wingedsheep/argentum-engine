package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.PermanentsSacrificedEvent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.dst.cards.DarksteelGargoyle
import com.wingedsheep.mtg.sets.definitions.lea.cards.Disenchant
import com.wingedsheep.mtg.sets.definitions.leg.cards.Boomerang
import com.wingedsheep.mtg.sets.definitions.plc.cards.RealityAcid
import com.wingedsheep.mtg.sets.definitions.usg.cards.Confiscate
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

/**
 * Reality Acid (PLC #45) — "Enchant permanent. Vanishing 3. When this Aura leaves the battlefield,
 * enchanted permanent's controller sacrifices it."
 *
 * The host is an indestructible Darksteel Gargoyle throughout, so only a sacrifice can put it into
 * a graveyard. A second creature on its side proves that nothing else is ever chosen.
 */
class RealityAcidScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(
            TestCards.all + listOf(RealityAcid, DarksteelGargoyle, Disenchant, Boomerang, Confiscate)
        )
        d.initMirrorMatch(deck = Deck.of("Island" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    /** Casts [cardName] at [target] and resolves the spell, but nothing it triggers. */
    fun GameTestDriver.cast(player: EntityId, cardName: String, target: EntityId): EntityId {
        giveMana(player, Color.BLUE, 6)
        giveMana(player, Color.WHITE, 1)
        val cardId = putCardInHand(player, cardName)
        castSpellWithTargets(player, cardId, listOf(ChosenTarget.Permanent(target)))
        bothPass()
        return cardId
    }

    fun GameTestDriver.toNextUpkeepOf(player: EntityId) {
        passPriorityUntil(Step.PRECOMBAT_MAIN)
        passPriorityUntil(Step.UPKEEP, player)
    }

    fun GameTestDriver.timeCounters(permanent: EntityId): Int =
        state.getEntity(permanent)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    /** Who sacrificed [permanent], in order. */
    fun GameTestDriver.sacrificersOf(permanent: EntityId): List<EntityId> =
        events.filterIsInstance<PermanentsSacrificedEvent>()
            .filter { permanent in it.permanentIds }
            .map { it.playerId }

    test("when the last time counter is removed, the enchanted permanent's controller sacrifices it") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val gargoyle = d.putCreatureOnBattlefield(opponent, "Darksteel Gargoyle")
        d.putCreatureOnBattlefield(opponent, "Savannah Lions")

        val acid = d.cast(me, "Reality Acid", gargoyle)
        d.timeCounters(acid) shouldBe 3

        for (remaining in listOf(2, 1)) {
            d.toNextUpkeepOf(me)
            d.bothPass() // countdown
            d.timeCounters(acid) shouldBe remaining
            d.findPermanent(opponent, "Darksteel Gargoyle").shouldNotBeNull()
        }

        d.toNextUpkeepOf(me)
        d.bothPass() // countdown removes the last counter
        d.bothPass() // vanishing sacrifices the Aura
        d.getGraveyardCardNames(me) shouldContain "Reality Acid"
        d.findPermanent(opponent, "Darksteel Gargoyle").shouldNotBeNull()

        d.bothPass() // leaves-the-battlefield trigger

        d.findPermanent(opponent, "Darksteel Gargoyle") shouldBe null
        d.sacrificersOf(gargoyle) shouldBe listOf(opponent)
        d.findPermanent(opponent, "Savannah Lions").shouldNotBeNull()
    }

    test("destroying the Aura early also makes the controller sacrifice the enchanted permanent") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val gargoyle = d.putCreatureOnBattlefield(opponent, "Darksteel Gargoyle")
        d.putCreatureOnBattlefield(opponent, "Savannah Lions")
        val acid = d.cast(me, "Reality Acid", gargoyle)

        d.cast(me, "Disenchant", acid)
        d.getGraveyardCardNames(me) shouldContain "Reality Acid"
        d.bothPass() // leaves-the-battlefield trigger

        d.findPermanent(opponent, "Darksteel Gargoyle") shouldBe null
        d.sacrificersOf(gargoyle) shouldBe listOf(opponent)
        d.findPermanent(opponent, "Savannah Lions").shouldNotBeNull()
    }

    test("returning the Aura to its owner's hand also triggers the sacrifice") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val gargoyle = d.putCreatureOnBattlefield(opponent, "Darksteel Gargoyle")
        val acid = d.cast(me, "Reality Acid", gargoyle)

        d.cast(me, "Boomerang", acid)
        d.findCardInHand(me, "Reality Acid").shouldNotBeNull()
        d.bothPass() // leaves-the-battlefield trigger

        d.findPermanent(opponent, "Darksteel Gargoyle") shouldBe null
        d.sacrificersOf(gargoyle) shouldBe listOf(opponent)
    }

    test("the permanent's current controller sacrifices it, not its owner") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val gargoyle = d.putCreatureOnBattlefield(opponent, "Darksteel Gargoyle")
        val acid = d.cast(me, "Reality Acid", gargoyle)
        d.cast(me, "Confiscate", gargoyle)
        d.state.projectedState.getController(gargoyle) shouldBe me

        d.cast(me, "Disenchant", acid)
        d.bothPass() // leaves-the-battlefield trigger

        d.state.getBattlefield().contains(gargoyle) shouldBe false
        d.sacrificersOf(gargoyle) shouldBe listOf(me)
    }

    test("if the enchanted permanent leaves first, nothing is sacrificed") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.getOpponent(me)
        val gargoyle = d.putCreatureOnBattlefield(opponent, "Darksteel Gargoyle")
        d.putCreatureOnBattlefield(opponent, "Savannah Lions")
        d.putCreatureOnBattlefield(me, "Savannah Lions")
        d.cast(me, "Reality Acid", gargoyle)

        d.cast(me, "Boomerang", gargoyle)
        d.getGraveyardCardNames(me) shouldContain "Reality Acid"
        d.bothPass() // leaves-the-battlefield trigger finds no permanent

        d.findCardInHand(opponent, "Darksteel Gargoyle").shouldNotBeNull()
        d.findPermanent(opponent, "Savannah Lions").shouldNotBeNull()
        d.findPermanent(me, "Savannah Lions").shouldNotBeNull()
        d.events.filterIsInstance<PermanentsSacrificedEvent>() shouldBe emptyList()
    }
})

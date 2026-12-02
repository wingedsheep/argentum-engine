package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.FallenFerromancer
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/** Fallen Ferromancer — infect; "{1}{R}, {T}: This creature deals 1 damage to any target." */
class FallenFerromancerScenarioTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.ferromancer(): EntityId =
        putCreatureOnBattlefield(player1, "Fallen Ferromancer").also { removeSummoningSickness(it) }

    fun GameTestDriver.ping(source: EntityId, target: ChosenTarget) {
        giveMana(player1, Color.RED, 1)
        giveColorlessMana(player1, 1)
        submit(
            ActivateAbility(
                playerId = player1,
                sourceId = source,
                abilityId = FallenFerromancer.activatedAbilities.single().id,
                targets = listOf(target)
            )
        ).error shouldBe null
        isTapped(source) shouldBe true
    }

    fun GameTestDriver.counters(id: EntityId, type: CounterType): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(type) ?: 0

    test("a player gets a poison counter and loses no life") {
        val d = driver()

        d.ping(d.ferromancer(), ChosenTarget.Player(d.player2))
        d.bothPass()

        d.counters(d.player2, CounterType.POISON) shouldBe 1
        d.assertLifeTotal(d.player2, 20)
        d.counters(d.player1, CounterType.POISON) shouldBe 0
    }

    test("a creature gets a -1/-1 counter and no marked damage") {
        val d = driver()
        val spider = d.putCreatureOnBattlefield(d.player2, "Giant Spider")

        d.ping(d.ferromancer(), ChosenTarget.Permanent(spider))
        d.bothPass()

        d.counters(spider, CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
        d.state.projectedState.getPower(spider) shouldBe 1
        d.state.projectedState.getToughness(spider) shouldBe 3
        (d.state.getEntity(spider)?.get<DamageComponent>()?.amount ?: 0) shouldBe 0
    }

    test("a planeswalker loses a loyalty counter as usual") {
        val d = driver()
        val karn = d.putPermanentOnBattlefield(d.player2, "Karn Liberated")
        d.addComponent(karn, CountersComponent(mapOf(CounterType.LOYALTY to 6)))

        d.ping(d.ferromancer(), ChosenTarget.Permanent(karn))
        d.bothPass()

        d.counters(karn, CounterType.LOYALTY) shouldBe 5
        d.counters(d.player2, CounterType.POISON) shouldBe 0
    }

    test("killed in response, it still deals infect damage by last-known information") {
        val d = driver()
        val ferromancer = d.ferromancer()
        val bolt = d.putCardInHand(d.player1, "Lightning Bolt")

        d.ping(ferromancer, ChosenTarget.Player(d.player2))
        d.giveMana(d.player1, Color.RED, 1)
        d.castSpellWithTargets(d.player1, bolt, listOf(ChosenTarget.Permanent(ferromancer))).error shouldBe null
        d.bothPass()
        d.assertInGraveyard(d.player1, "Fallen Ferromancer")
        d.counters(d.player2, CounterType.POISON) shouldBe 0
        d.bothPass()

        d.counters(d.player2, CounterType.POISON) shouldBe 1
        d.assertLifeTotal(d.player2, 20)
    }
})

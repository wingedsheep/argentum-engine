package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.DistributeDecision
import com.wingedsheep.engine.core.DistributionResponse
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.handlers.effects.AnnouncedDivision
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "Prevent the next N damage that would be dealt this turn to any number of targets, divided as you
 * choose" — `Effects.PreventDamage(amount, dividedAmongTargets = true)`.
 *
 * The division is announced with the targets, at least 1 each (CR 601.2d), and is never remade: each
 * target carries its own shield for its share, and the share of a target that became illegal is lost
 * (CR 608.2b).
 */
class DividedPreventionShieldTest : FunSpec({

    fun shield(amount: DynamicAmount) = Effects.PreventDamage(amount = amount, dividedAmongTargets = true)

    // Remedy's shape.
    val mend = card("Divided Mend") {
        manaCost = "{W}"
        typeLine = "Instant"
        spell {
            target = AnyTarget(count = 5, minCount = 0, optional = true)
            effect = shield(DynamicAmount.Fixed(5))
        }
    }

    // Pollen Remedy's shape: 3, or 6 when kicked.
    val kickedMend = card("Kicked Mend") {
        manaCost = "{W}"
        typeLine = "Instant"
        keywordAbility(KeywordAbility.kicker("{1}"))
        spell {
            target = AnyTarget(count = 3, minCount = 0, optional = true)
            effect = shield(DynamicAmount.Fixed(3))
            kickerTarget = AnyTarget(count = 6, minCount = 0, optional = true)
            kickerEffect = shield(DynamicAmount.Fixed(6))
        }
    }

    val xMend = card("X Mend") {
        manaCost = "{X}{W}"
        typeLine = "Instant"
        spell {
            target = AnyTarget(count = 5, minCount = 0, optional = true)
            effect = shield(DynamicAmounts.xValue())
        }
    }

    val mendingRod = card("Mending Rod") {
        manaCost = "{0}"
        typeLine = "Artifact"
        activatedAbility {
            cost = Costs.Tap
            target = AnyTarget(count = 4, minCount = 0, optional = true)
            effect = shield(DynamicAmount.Fixed(4))
        }
    }

    val groupedMend = card("Malformed Mend") {
        manaCost = "{W}"
        typeLine = "Instant"
        spell {
            target = AnyTarget()
            effect = Effects.PreventDamage(
                amount = DynamicAmount.Fixed(2), dividedAmongTargets = true, toGroup = GameObjectFilter.Creature
            )
        }
    }

    val jolt = card("Three Jolt") {
        manaCost = "{R}"
        typeLine = "Instant"
        spell {
            val victim = target(com.wingedsheep.sdk.dsl.Targets.Any)
            effect = Effects.DealDamage(3, victim)
        }
    }

    val cards = listOf(mend, kickedMend, xMend, mendingRod, groupedMend, jolt)

    fun newGame() = GameTestDriver().apply {
        registerCards(TestCards.all + cards)
        initMirrorMatch(Deck.of("Plains" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.targetOf(id: EntityId): ChosenTarget =
        if (id == player1 || id == player2) ChosenTarget.Player(id) else ChosenTarget.Permanent(id)

    fun GameTestDriver.cast(
        name: String, targets: List<EntityId>, division: Map<EntityId, Int>?, mana: Int = 1, x: Int? = null
    ) = run {
        val spell = putCardInHand(player1, name)
        giveMana(player1, Color.WHITE, mana)
        submit(CastSpell(player1, spell, targets.map { targetOf(it) }, xValue = x,
            damageDistribution = division, paymentStrategy = PaymentStrategy.FromPool))
    }

    fun GameTestDriver.jolt(victim: EntityId) {
        val spell = putCardInHand(player1, "Three Jolt")
        giveMana(player1, Color.RED, 1)
        submit(CastSpell(player1, spell, listOf(targetOf(victim)), paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
        bothPass().error shouldBe null
    }

    fun GameTestDriver.damage(id: EntityId): Int = state.getEntity(id)?.get<DamageComponent>()?.amount ?: 0

    test("the offer asks for the division and names what is divided") {
        val d = newGame()
        d.putCardInHand(d.player1, "Divided Mend")
        d.giveMana(d.player1, Color.WHITE, 1)

        val offer = d.legalActions(d.player1).single { (it.action as? CastSpell) != null && it.description.contains("Divided Mend") }
        offer.requiresDamageDistribution shouldBe true
        offer.totalDamageToDistribute shouldBe 5
        offer.minDamagePerTarget shouldBe 1
        offer.distributionUnit shouldBe AnnouncedDivision.PREVENTION_UNIT
    }

    test("each target gets its own shield for exactly its share") {
        val d = newGame()
        val courser = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        d.cast("Divided Mend", listOf(d.player1, courser), mapOf(d.player1 to 4, courser to 1)).error shouldBe null
        d.bothPass().error shouldBe null

        d.jolt(d.player1)
        d.getLifeTotal(d.player1) shouldBe 20
        d.jolt(d.player1)
        d.getLifeTotal(d.player1) shouldBe 18 // one left of four

        // The player's unspent point never moved here: 3 damage, 1 prevented.
        d.jolt(courser)
        d.damage(courser) shouldBe 2
    }

    test("a multi-target cast must divide the whole pool with at least 1 each (CR 601.2d)") {
        val d = newGame()
        val courser = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        val targets = listOf(d.player1, courser)
        d.cast("Divided Mend", targets, null).error shouldNotBe null
        d.cast("Divided Mend", targets, mapOf(d.player1 to 5, courser to 0)).error shouldNotBe null
        d.cast("Divided Mend", targets, mapOf(d.player1 to 3, courser to 1)).error shouldNotBe null
        d.cast("Divided Mend", targets, mapOf(d.player1 to 3, courser to 2)).error shouldBe null
    }

    test("a target that became illegal takes its share with it (CR 608.2b)") {
        val d = newGame()
        val courser = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        d.cast("Divided Mend", listOf(d.player1, courser), mapOf(d.player1 to 1, courser to 4)).error shouldBe null
        d.moveToGraveyard(courser)
        d.bothPass().error shouldBe null

        d.jolt(d.player1)
        d.getLifeTotal(d.player1) shouldBe 18
    }

    test("a lone target takes the whole pool, and no targets is a legal choice") {
        val d = newGame()
        d.cast("Divided Mend", emptyList(), null).error shouldBe null
        d.bothPass().error shouldBe null
        d.cast("Divided Mend", listOf(d.player1), null).error shouldBe null
        d.bothPass().error shouldBe null

        d.jolt(d.player1)
        d.jolt(d.player1)
        d.getLifeTotal(d.player1) shouldBe 19
    }

    test("a kicked cast divides the kicked amount") {
        val d = newGame()
        d.putCardInHand(d.player1, "Kicked Mend")
        d.giveMana(d.player1, Color.WHITE, 2)

        val offers = d.legalActions(d.player1).filter { it.action is CastSpell && it.requiresDamageDistribution }
        offers.map { it.totalDamageToDistribute }.toSet() shouldBe setOf(3, 6)
        offers.map { it.distributionUnit }.toSet() shouldBe setOf(AnnouncedDivision.PREVENTION_UNIT)
    }

    test("an X pool is priced for every X and checked against the announced one") {
        val d = newGame()
        val courser = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        d.putCardInHand(d.player1, "X Mend")
        d.giveMana(d.player1, Color.WHITE, 3)
        val offer = d.legalActions(d.player1).single { it.action is CastSpell && it.requiresDamageDistribution }
        offer.totalDamageByX shouldBe mapOf(0 to 0, 1 to 1, 2 to 2)

        val targets = listOf(d.player1, courser)
        d.cast("X Mend", targets, mapOf(d.player1 to 2, courser to 1), mana = 0, x = 2).error shouldNotBe null
        d.cast("X Mend", targets, mapOf(d.player1 to 1, courser to 1), mana = 0, x = 2).error shouldBe null
    }

    test("an ability activated without a split asks for one as it resolves") {
        val d = newGame()
        val rod = d.putPermanentOnBattlefield(d.player1, "Mending Rod")
        val courser = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        d.submit(ActivateAbility(d.player1, rod, mendingRod.activatedAbilities.single().id,
            targets = listOf(ChosenTarget.Player(d.player1), ChosenTarget.Permanent(courser)))).error shouldBe null
        d.bothPass().error shouldBe null

        val divide = d.pendingDecision.shouldBeInstanceOf<DistributeDecision>()
        divide.preventsDamage shouldBe true
        divide.prompt shouldBe "Divide 4 damage prevention among 2 targets"
        d.submitDecision(d.player1, DistributionResponse(divide.id, mapOf(d.player1 to 1, courser to 3))).error shouldBe null

        d.jolt(courser)
        d.damage(courser) shouldBe 0
        d.jolt(d.player1)
        d.getLifeTotal(d.player1) shouldBe 18
    }

    test("a divided shield over a group installs nothing rather than guess a scope") {
        val d = newGame()
        d.cast("Malformed Mend", listOf(d.player1), null).error shouldBe null
        d.bothPass()
        d.state.floatingEffects shouldBe emptyList()
    }
})

package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.DistributeDecision
import com.wingedsheep.engine.core.DistributionResponse
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * CR 601.2d: an amount divided "among one or more targets" is announced as the spell or ability goes
 * on the stack, so a lone target's share is as fixed as each of several — a pool that moves before
 * resolution doesn't change it.
 */
class SoleTargetDivisionTest : FunSpec({
    val lands = DynamicAmounts.landsYouControl()

    val wall = card("Division Wall") {
        manaCost = "{2}"; typeLine = "Creature — Wall"; power = 0; toughness = 20
    }
    val damageTrigger = card("Division Trigger") {
        manaCost = "{0}"; typeLine = "Creature — Elemental"; power = 1; toughness = 1
        triggeredAbility {
            trigger = Triggers.self.enters()
            targets(TargetFilter.Creature, minCount = 0, unlimited = true, dynamicMaxCount = lands)
            effect = Effects.DividedDamage(dynamicTotal = lands)
        }
    }
    val counterTrigger = card("Division Counters") {
        manaCost = "{0}"; typeLine = "Creature — Elemental"; power = 1; toughness = 1
        triggeredAbility {
            trigger = Triggers.self.enters()
            targets(TargetFilter.Creature, minCount = 0, unlimited = true, dynamicMaxCount = lands)
            effect = Effects.DistributeCountersAmongTargets(lands)
        }
    }
    val scopedTrigger = card("Scoped Division Trigger") {
        manaCost = "{0}"; typeLine = "Creature — Elemental"; power = 1; toughness = 1
        triggeredAbility {
            trigger = Triggers.self.enters()
            val tapped = target(TargetFilter.Creature)
            val damaged = targets(AnyTarget(count = 2, minCount = 0))
            effect = Effects.Tap(tapped) then Effects.DividedDamage(dynamicTotal = lands, among = damaged)
        }
    }
    val dyingTrigger = card("Dying Division") {
        manaCost = "{0}"; typeLine = "Creature — Elemental"; power = 3; toughness = 1
        triggeredAbility {
            trigger = Triggers.self.dies()
            targets(TargetFilter.Creature, count = 2, minCount = 0)
            effect = Effects.DividedDamage(dynamicTotal = DynamicAmounts.sourcePower())
        }
    }
    val activated = card("Division Engine") {
        manaCost = "{0}"; typeLine = "Artifact"
        activatedAbility {
            cost = Costs.Tap
            targets(TargetFilter.Creature, minCount = 0, unlimited = true, dynamicMaxCount = lands)
            effect = Effects.DividedDamage(dynamicTotal = lands)
        }
    }
    val spell = card("Division Spell") {
        manaCost = "{0}"; typeLine = "Instant"
        spell {
            targets(TargetFilter.Creature, minCount = 0, unlimited = true, dynamicMaxCount = lands)
            effect = Effects.DividedDamage(dynamicTotal = lands)
        }
    }
    val copyTrigger = card("Copy A Trigger") {
        manaCost = "{0}"; typeLine = "Instant"
        spell { effect = Effects.CopyTargetTriggeredAbility(target(TargetFilter.TriggeredAbilityOnStack)) }
    }
    val copyAny = card("Copy Anything") {
        manaCost = "{0}"; typeLine = "Instant"
        spell { effect = Effects.CopyTargetSpellOrAbility(target(TargetFilter.SpellOrAbilityOnStack)) }
    }

    class Board(val d: GameTestDriver) {
        val one = d.putCreatureOnBattlefield(d.player2, "Division Wall")
        val two = d.putCreatureOnBattlefield(d.player2, "Division Wall")

        init {
            repeat(3) { d.putLandOnBattlefield(d.player1, "Mountain") }
        }

        fun damage(id: EntityId) = d.state.getEntity(id)?.get<DamageComponent>()?.amount ?: 0
        fun moreLands() = repeat(2) { d.putLandOnBattlefield(d.player1, "Mountain") }

        /** Casts [name] and resolves it, leaving its enters trigger asking for targets. */
        fun enter(name: String) {
            d.castSpell(d.player1, d.putCardInHand(d.player1, name)).error shouldBe null
            d.bothPass().error shouldBe null
        }

        fun activate(target: EntityId) {
            val engine = d.putPermanentOnBattlefield(d.player1, "Division Engine")
            d.submit(ActivateAbility(d.player1, engine, activated.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(target)))).error shouldBe null
        }

        fun copyTop(with: String, onto: EntityId) {
            val top = d.getTopOfStack()!!
            d.castSpellWithTargets(d.player1, d.putCardInHand(d.player1, with), listOf(ChosenTarget.Spell(top))).error shouldBe null
            d.bothPass().error shouldBe null
            d.submitTargetSelection(d.player1, listOf(onto)).error shouldBe null
        }

        fun resolveAll() {
            while (d.state.stack.isNotEmpty()) d.bothPass().error shouldBe null
        }
    }

    fun board(): Board {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(wall, damageTrigger, counterTrigger, scopedTrigger, dyingTrigger, activated, spell, copyTrigger, copyAny))
        d.initMirrorMatch(Deck.of("Mountain" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return Board(d)
    }

    test("a triggered ability's lone target") {
        val b = board()
        b.enter("Division Trigger")
        b.d.submitTargetSelection(b.d.player1, listOf(b.one)).error shouldBe null
        b.moreLands()
        b.resolveAll()
        b.damage(b.one) shouldBe 3
    }

    test("a triggered counter distribution's lone target") {
        val b = board()
        b.enter("Division Counters")
        b.d.submitTargetSelection(b.d.player1, listOf(b.one)).error shouldBe null
        b.moreLands()
        b.resolveAll()
        b.d.state.getEntity(b.one)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 3
    }

    test("an activated ability's lone target") {
        val b = board()
        b.activate(b.one)
        b.moreLands()
        b.resolveAll()
        b.damage(b.one) shouldBe 3
    }

    test("a spell's lone target") {
        val b = board()
        b.d.castSpell(b.d.player1, b.d.putCardInHand(b.d.player1, "Division Spell"), listOf(b.one)).error shouldBe null
        b.moreLands()
        b.resolveAll()
        b.damage(b.one) shouldBe 3
    }

    test("a division scoped to one target word is announced among that word's targets only") {
        val b = board()
        b.enter("Scoped Division Trigger")
        b.d.submitMultiTargetSelection(b.d.player1, mapOf(0 to listOf(b.one), 1 to listOf(b.two))).error shouldBe null
        b.d.pendingDecision shouldBe null
        b.moreLands()
        b.resolveAll()
        (b.damage(b.one) to b.damage(b.two)) shouldBe (0 to 3)
    }

    test("a scoped division whose own word has no targets divides nothing") {
        val b = board()
        b.enter("Scoped Division Trigger")
        b.d.submitMultiTargetSelection(b.d.player1, mapOf(0 to listOf(b.one), 1 to emptyList())).error shouldBe null
        b.resolveAll()
        b.damage(b.one) shouldBe 0
        b.d.isTapped(b.one) shouldBe true
    }

    test("the source's last-known power is what several targets divide") {
        val b = board()
        val dying = b.d.putCreatureOnBattlefield(b.d.player1, "Dying Division")
        b.d.castSpell(b.d.player1, b.d.putCardInHand(b.d.player1, "Division Spell"), listOf(dying)).error shouldBe null
        b.d.bothPass().error shouldBe null
        b.d.submitTargetSelection(b.d.player1, listOf(b.one, b.two)).error shouldBe null
        val division = b.d.pendingDecision.shouldBeInstanceOf<DistributeDecision>()
        division.totalAmount shouldBe 3
        b.d.submitDecision(b.d.player1, DistributionResponse(division.id, mapOf(b.one to 1, b.two to 2))).error shouldBe null
        b.resolveAll()
        (b.damage(b.one) to b.damage(b.two)) shouldBe (1 to 2)
    }

    // CR 707.10: the copy has the original's division; CR 707.10c: a new target takes over the share.
    for (copier in listOf("Copy A Trigger", "Copy Anything")) {
        test("a copied trigger's new target takes the original's share ($copier)") {
            val b = board()
            b.enter("Division Trigger")
            b.d.submitTargetSelection(b.d.player1, listOf(b.one)).error shouldBe null
            b.moreLands()
            b.copyTop(copier, onto = b.two)
            b.resolveAll()
            (b.damage(b.one) to b.damage(b.two)) shouldBe (3 to 3)
        }
    }

    test("a copied activated ability's new target takes the original's share") {
        val b = board()
        b.activate(b.one)
        b.moreLands()
        b.copyTop("Copy Anything", onto = b.two)
        b.resolveAll()
        (b.damage(b.one) to b.damage(b.two)) shouldBe (3 to 3)
    }
})

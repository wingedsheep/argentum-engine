package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantReplacementEffect
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe

/**
 * [GrantReplacementEffect]: "All Slivers have 'If this permanent would be put into a graveyard, …
 * instead'". Each holder has the replacement as its own ability (Layer 6, CR 613.1f), so it is
 * about the holder, lasts only while the granter grants it, and is gone once the holder loses its
 * abilities. Every replacement reader meets it through `GameState.activeReplacementSource`.
 */
class GrantReplacementEffectTest : FunSpec({
    val toLibrary = RedirectZoneChange(
        newDestination = Zone.LIBRARY,
        appliesTo = EventPattern.ZoneChangeEvent(to = Zone.GRAVEYARD),
        selfOnly = true,
    )
    val slivers = GroupFilter(GameObjectFilter.Permanent.withSubtype("Sliver"))

    val shepherd = card("Test Shepherd Sliver") {
        manaCost = "{3}{W}"
        typeLine = "Creature — Sliver"
        power = 2
        toughness = 2
        staticAbility { ability = GrantReplacementEffect(toLibrary, slivers) }
    }
    val shrine = card("Test Sliver Shrine") {
        manaCost = "{2}"
        typeLine = "Enchantment"
        staticAbility { ability = GrantReplacementEffect(toLibrary, slivers) }
    }
    val drone = card("Test Drone Sliver") {
        manaCost = "{1}"
        typeLine = "Creature — Sliver"
        power = 1
        toughness = 1
    }
    val ward = card("Test Warding Banner") {
        manaCost = "{2}"
        typeLine = "Enchantment"
        staticAbility {
            ability = GrantReplacementEffect(
                PreventDamage(appliesTo = EventPattern.DamageEvent(recipient = Recipient.Self)),
                GroupFilter(GameObjectFilter.Creature.youControl()),
            )
        }
    }

    val petroglyphs = card("Test Petroglyphs") {
        manaCost = "{3}{G}"
        typeLine = "Enchantment"
        staticAbility { ability = ModifyStats(2, 2, GroupFilter(Filters.CreatureWithNoAbilities)) }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(shepherd, shrine, drone, ward, petroglyphs))
        initMirrorMatch(Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.run(effect: Effect, targets: List<EntityId> = emptyList()) {
        val me = activePlayer!!
        val result = services.effectExecutorRegistry.execute(
            state, effect,
            EffectContext(sourceId = null, controllerId = me, targets = targets.map { ChosenTarget.Permanent(it) })
        )
        result.error shouldBe null
        replaceState(result.state)
    }

    fun GameTestDriver.destroy(id: EntityId) = run(Effects.Destroy(EffectTarget.ContextTarget(0)), listOf(id))

    test("a Sliver that would be put into a graveyard goes on top of its owner's library instead") {
        val d = driver(); val me = d.activePlayer!!
        d.putCreatureOnBattlefield(me, shepherd.name)
        val sliver = d.putCreatureOnBattlefield(me, drone.name)

        d.destroy(sliver)

        d.state.getLibrary(me).first() shouldBe sliver
        d.getGraveyard(me) shouldNotContain sliver
    }

    test("a permanent the filter doesn't name still goes to the graveyard") {
        val d = driver(); val me = d.activePlayer!!
        d.putCreatureOnBattlefield(me, shepherd.name)
        val bears = d.putCreatureOnBattlefield(me, "Grizzly Bears")

        d.destroy(bears)

        d.getGraveyard(me) shouldContain bears
    }

    test("the grant reaches an opponent's Sliver, which goes on top of its own owner's library") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.putPermanentOnBattlefield(me, shrine.name)
        val theirs = d.putCreatureOnBattlefield(opp, drone.name)

        d.destroy(theirs)

        d.state.getLibrary(opp).first() shouldBe theirs
    }

    test("the granting Sliver and the Slivers dying with it are all covered") {
        val d = driver(); val me = d.activePlayer!!
        val lord = d.putCreatureOnBattlefield(me, shepherd.name)
        val sliver = d.putCreatureOnBattlefield(me, drone.name)
        val bears = d.putCreatureOnBattlefield(me, "Grizzly Bears")

        d.run(Effects.DestroyAll(GameObjectFilter.Creature))

        d.state.getLibrary(me).take(2).toSet() shouldBe setOf(lord, sliver)
        d.getGraveyard(me) shouldContain bears
    }

    test("the grant ends when the granter leaves the battlefield") {
        val d = driver(); val me = d.activePlayer!!
        val source = d.putPermanentOnBattlefield(me, shrine.name)
        val sliver = d.putCreatureOnBattlefield(me, drone.name)

        d.moveToGraveyard(source)
        d.destroy(sliver)

        d.getGraveyard(me) shouldContain sliver
    }

    test("a holder that loses all abilities loses the granted replacement") {
        val d = driver(); val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, shrine.name)
        val sliver = d.putCreatureOnBattlefield(me, drone.name)

        d.run(Effects.RemoveAllAbilities(EffectTarget.ContextTarget(0)), listOf(sliver))
        d.state.activeReplacementSource(sliver) shouldBe null
        d.destroy(sliver)

        d.getGraveyard(me) shouldContain sliver
    }

    test("a granted damage replacement is read by the damage path too") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.putPermanentOnBattlefield(me, ward.name)
        val mine = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        val theirs = d.putCreatureOnBattlefield(opp, "Grizzly Bears")

        d.run(Effects.DealDamage(1, EffectTarget.ContextTarget(0)), listOf(mine))
        d.run(Effects.DealDamage(1, EffectTarget.ContextTarget(0)), listOf(theirs))

        (d.state.getEntity(mine)?.get<DamageComponent>()?.amount ?: 0) shouldBe 0
        (d.state.getEntity(theirs)?.get<DamageComponent>()?.amount ?: 0) shouldBe 1
    }

    test("a holder granted the replacement after losing its abilities keeps it") {
        val d = driver(); val me = d.activePlayer!!
        val sliver = d.putCreatureOnBattlefield(me, drone.name)

        d.run(Effects.RemoveAllAbilities(EffectTarget.ContextTarget(0)), listOf(sliver))
        d.putPermanentOnBattlefield(me, shrine.name)
        d.destroy(sliver)

        d.state.getLibrary(me).first() shouldBe sliver
    }

    test("a creature whose only ability is a granted replacement has an ability") {
        val d = driver(); val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, petroglyphs.name)
        val sliver = d.putCreatureOnBattlefield(me, drone.name)
        d.state.projectedState.getPower(sliver) shouldBe 3

        d.putPermanentOnBattlefield(me, shrine.name)

        d.state.projectedState.getPower(sliver) shouldBe 1
    }
})

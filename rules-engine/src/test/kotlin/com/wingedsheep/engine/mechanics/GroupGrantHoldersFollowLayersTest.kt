package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * A lord that grants its group an ability generating a continuous effect of its own ("All Sliver
 * creatures have 'This creature gets +1/+1 …'") gives that ability to the objects in the group once
 * control (Layer 2, CR 613.1b) and types (Layer 4, CR 613.1d) have applied — the granted ability is
 * a Layer 6 effect (CR 613.1f), so its set is read after both. The holder then generates the
 * effect itself, so a creature another effect made a Sliver has it, a Sliver that stopped being one
 * doesn't, and a stolen Sliver follows its new controller's "Slivers you control".
 */
class GroupGrantHoldersFollowLayersTest : FunSpec({
    val pumpAndFly = CompositeStaticAbility(listOf(ModifyStats(1, 1, Filters.Self), GrantKeyword(Keyword.FLYING, Filters.Self)))
    val lord = card("Test Sliver Lord") {
        typeLine = "Creature — Sliver"
        power = 1; toughness = 1
        staticAbility {
            ability = GrantStaticAbility(pumpAndFly, GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.SLIVER)))
        }
    }
    val captain = card("Test Sliver Captain") {
        typeLine = "Artifact"
        staticAbility {
            ability = GrantStaticAbility(
                ModifyStats(1, 1, Filters.Self),
                GroupFilter(GameObjectFilter.Creature.withSubtype(Subtype.SLIVER).youControl())
            )
        }
    }
    val plainSliver = card("Test Plain Sliver") {
        typeLine = "Creature — Sliver"
        power = 1; toughness = 1
    }
    val hive = card("Test Hive") {
        typeLine = "Artifact"
        staticAbility { ability = GrantSubtype(Subtype.SLIVER.value, GroupFilter.AllCreaturesYouControl) }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(lord, captain, plainSliver, hive))
        initMirrorMatch(Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.resolve(effect: Effect, target: EntityId, controller: EntityId) {
        val result = services.effectExecutorRegistry.execute(
            state, effect,
            EffectContext(sourceId = null, controllerId = controller, targets = listOf(ChosenTarget.Permanent(target)))
        )
        result.error shouldBe null
        replaceState(result.state)
    }

    fun GameTestDriver.stats(id: EntityId) = state.projectedState.let { it.getPower(id) to it.getToughness(id) }

    test("a creature a Layer-4 effect makes a Sliver has the granted ability: its stats and keyword parts apply") {
        val d = driver(); val me = d.activePlayer!!
        val bears = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        d.putPermanentOnBattlefield(me, lord.name)
        d.stats(bears) shouldBe (2 to 2)

        d.putPermanentOnBattlefield(me, hive.name)
        d.stats(bears) shouldBe (3 to 3)
        d.state.projectedState.hasKeyword(bears, Keyword.FLYING) shouldBe true
    }

    test("two lords are two granted abilities, each followed to the new Sliver") {
        val d = driver(); val me = d.activePlayer!!
        val bears = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        d.putPermanentOnBattlefield(me, lord.name)
        d.putPermanentOnBattlefield(me, lord.name)
        d.putPermanentOnBattlefield(me, hive.name)
        d.stats(bears) shouldBe (4 to 4)
    }

    test("a Sliver that stops being a Sliver no longer has the granted ability, its own included") {
        val d = driver(); val me = d.activePlayer!!
        val source = d.putPermanentOnBattlefield(me, lord.name)
        val other = d.putCreatureOnBattlefield(me, plainSliver.name)
        d.stats(source) shouldBe (2 to 2)
        d.stats(other) shouldBe (2 to 2)

        d.resolve(Effects.SetCreatureSubtypes(setOf("Bear"), EffectTarget.ContextTarget(0), Duration.EndOfTurn), source, me)
        d.stats(source) shouldBe (1 to 1)
        d.state.projectedState.hasKeyword(source, Keyword.FLYING) shouldBe false
        // Its ability still reaches the Slivers that remain.
        d.stats(other) shouldBe (2 to 2)
    }

    test("a stolen Sliver follows its new controller's 'Slivers you control'") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.putPermanentOnBattlefield(me, captain.name)
        val mine = d.putCreatureOnBattlefield(me, plainSliver.name)
        val theirs = d.putCreatureOnBattlefield(opp, plainSliver.name)
        d.stats(mine) shouldBe (2 to 2)
        d.stats(theirs) shouldBe (1 to 1)

        d.resolve(Effects.GainControl(EffectTarget.ContextTarget(0)), mine, opp)
        d.resolve(Effects.GainControl(EffectTarget.ContextTarget(0)), theirs, me)
        d.stats(mine) shouldBe (1 to 1)
        d.stats(theirs) shouldBe (2 to 2)
    }
})

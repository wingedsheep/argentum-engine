package com.wingedsheep.engine.handlers.effects

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.handlers.effects.permanent.types.ChangeGroupColorExecutor
import com.wingedsheep.engine.handlers.effects.permanent.types.SetGroupCreatureSubtypesExecutor
import com.wingedsheep.engine.mechanics.combat.CombatDamageUtils
import com.wingedsheep.engine.mechanics.matchesStaticGroup
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.battlefield.PairedComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.AssignDamageEqualToToughness
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.ReduceActivatedAbilityCost
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ChangeGroupColorEffect
import com.wingedsheep.sdk.scripting.effects.SetGroupCreatureSubtypesEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class GroupResolutionTest : FunSpec({
    fun driver() = GameTestDriver().also {
        it.registerCards(TestCards.all)
        it.initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
    }

    test("relative scopes select only their objects and missing links select nothing") {
        val d = driver()
        val source = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val host = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val context = EffectContext(sourceId = source, controllerId = d.player1)
        fun members(group: GroupFilter) =
            BattlefieldFilterUtils.resolveGroup(d.state, group, context, d.services.predicateEvaluator).toSet()

        members(GroupFilter.source()) shouldBe setOf(source)
        val lost = context.copy(sourceReferenceLost = true)
        BattlefieldFilterUtils.resolveGroup(d.state, GroupFilter.source(), lost, d.services.predicateEvaluator) shouldBe emptyList()
        members(GroupFilter.specific(host)) shouldBe setOf(host)
        members(GroupFilter.specific(d.player1)) shouldBe emptySet()
        members(GroupFilter.attachedCreature()) shouldBe emptySet()
        members(GroupFilter.chosenCreature()) shouldBe emptySet()
        members(GroupFilter.soulbondPair()) shouldBe emptySet()
        d.replaceState(d.state
            .updateEntity(source) { it.with(AttachedToComponent(host)).with(PairedComponent(host)) }
            .updateEntity(host) { it.with(PairedComponent(source)) })
        members(GroupFilter.attachedCreature()) shouldBe setOf(host)
        members(GroupFilter.soulbondPair()) shouldBe setOf(source, host)
        members(GroupFilter.soulbondPair().other()) shouldBe setOf(host)
    }

    test("a departed attachment still names the host it last had") {
        val d = driver()
        val host = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val source = EntityId.generate()
        val context = EffectContext(
            sourceId = source, controllerId = d.player1,
            lastKnownSourceSnapshot = EntitySnapshot(entityId = source, attachedTo = host)
        )
        BattlefieldFilterUtils.resolveGroup(
            d.state, GroupFilter.attachedCreature(), context, d.services.predicateEvaluator
        ) shouldBe listOf(host)
    }

    test("static subtype grants require a recorded choice and match that subtype only") {
        val d = driver()
        val source = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val bear = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val group = GroupFilter.ChosenSubtypeCreatures().other()
        fun matches() = d.services.predicateEvaluator.matchesStaticGroup(d.state, d.state.projectedState, source, bear, group)
        fun choose(type: String) {
            val choice = CastChoicesComponent(chosen = mapOf(ChoiceSlot.CREATURE_TYPE to ChoiceValue.TextChoice(type)))
            d.replaceState(d.state.updateEntity(source) { it.with(choice) })
        }
        matches() shouldBe false
        choose("Bear")
        matches() shouldBe true
        choose("Goblin")
        matches() shouldBe false
    }

    test("a conditional toughness grant checks the turn of its holder") {
        val d = driver()
        d.cardRegistry.register(card("Choice Test Combat") {
            manaCost = "{1}"
            typeLine = "Artifact"
            staticAbility {
                ability = ConditionalStaticAbility(
                    AssignDamageEqualToToughness(GroupFilter.chosenCreature(), onlyWhenToughnessGreaterThanPower = false),
                    Conditions.IsYourTurn
                )
            }
        })
        val chosen = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val choice = CastChoicesComponent(chosen = mapOf(ChoiceSlot.CREATURE to ChoiceValue.EntityChoice(chosen)))
        fun grant(player: EntityId): EntityId {
            val source = d.putPermanentOnBattlefield(player, "Choice Test Combat")
            d.replaceState(d.state.updateEntity(source) { it.with(choice) })
            return source
        }
        fun grantingSource() = CombatDamageUtils.toughnessDamageSource(
            d.state, d.state.projectedState, chosen, d.cardRegistry, d.services.predicateEvaluator
        )?.sourceId
        grant(d.player2)
        grantingSource() shouldBe null
        val activeGrant = grant(d.player1)
        grantingSource() shouldBe activeGrant
    }

    test("an activation discount for the chosen creature never reaches another permanent") {
        val d = driver()
        d.cardRegistry.register(card("Choice Test Discount") {
            manaCost = "{1}"
            typeLine = "Artifact"
            staticAbility {
                ability = ReduceActivatedAbilityCost(
                    filter = GroupFilter.chosenCreature(),
                    amount = DynamicAmount.Fixed(1)
                )
            }
        })
        val source = d.putPermanentOnBattlefield(d.player1, "Choice Test Discount")
        val chosen = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val other = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val choice = CastChoicesComponent(chosen = mapOf(ChoiceSlot.CREATURE to ChoiceValue.EntityChoice(chosen)))
        val state = d.state.updateEntity(source) { it.with(choice) }
        val costs = d.services.castPermissionUtils
        val cost = ManaCost.parse("{2}")
        costs.applyActivatedAbilityCostReduction(cost, d.state, chosen, d.player1).cmc shouldBe 2
        costs.applyActivatedAbilityCostReduction(cost, state, chosen, d.player1).cmc shouldBe 1
        costs.applyActivatedAbilityCostReduction(cost, state, other, d.player1).cmc shouldBe 2
    }

    test("the mana solver sees a mana ability granted only to the chosen creature") {
        val d = driver()
        d.cardRegistry.register(card("Choice Test Mana") {
            manaCost = "{1}"
            typeLine = "Artifact"
            staticAbility {
                ability = GrantActivatedAbility(
                    ability = ActivatedAbility(
                        id = AbilityId.next(),
                        cost = Costs.Tap,
                        effect = Effects.AddMana(Color.GREEN),
                        isManaAbility = true,
                        timing = TimingRule.ManaAbility
                    ),
                    filter = GroupFilter.chosenCreature()
                )
            }
        })
        val source = d.putPermanentOnBattlefield(d.player1, "Choice Test Mana")
        val chosen = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val other = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.removeSummoningSickness(chosen)
        d.removeSummoningSickness(other)
        val choice = CastChoicesComponent(chosen = mapOf(ChoiceSlot.CREATURE to ChoiceValue.EntityChoice(chosen)))
        val state = d.state.updateEntity(source) { it.with(choice) }
        d.services.manaSolver.findAvailableManaSources(state, d.player1).map { it.entityId } shouldBe listOf(chosen)
    }

    test("a group color change respects all exclusions together") {
        val d = driver()
        fun bear() = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val source = bear()
        val target = bear()
        val trigger = bear()
        val pinned = bear()
        val remaining = bear()
        d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val context = EffectContext(
            sourceId = source, controllerId = d.player1,
            targets = listOf(ChosenTarget.Permanent(target)), triggeringEntityId = trigger
        )
        val group = GroupFilter.OtherCreaturesYouControl.otherThanTarget().otherThanTriggeringEntity()
            .copy(excludedEntities = setOf(pinned))
        val result = ChangeGroupColorExecutor(d.services.predicateEvaluator).execute(
            d.state, ChangeGroupColorEffect(setOf("BLACK"), group), context
        )
        result.state.floatingEffects.single().effect.affectedEntities shouldBe setOf(remaining)
    }

    test("losing target zero never transfers its exclusion to target one") {
        val d = driver()
        val survivor = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val second = ChosenTarget.Permanent(survivor)
        val context = EffectContext(
            sourceId = null, controllerId = d.player1,
            targets = listOf(second), alignedTargets = listOf(null, second)
        )
        val group = GroupFilter.AllCreatures.otherThanTarget()
        BattlefieldFilterUtils.resolveGroup(d.state, group, context, d.services.predicateEvaluator) shouldBe listOf(survivor)
        ResolutionFilterBaker.bake(group, context, d.state).excludedEntities shouldBe emptySet()
    }

    test("chosen subtype reads the projected type and requires an actual choice") {
        val d = driver()
        val source = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val context = EffectContext(sourceId = source, controllerId = d.player1)
        val predicates = d.services.predicateEvaluator
        val changed = SetGroupCreatureSubtypesExecutor(predicates).execute(
            d.state, SetGroupCreatureSubtypesEffect(setOf("Shade"), GroupFilter.source()), context
        ).state
        val effect = ChangeGroupColorEffect(setOf("BLACK"), GroupFilter.ChosenSubtypeCreatures("type"))
        val executor = ChangeGroupColorExecutor(predicates)
        executor.execute(changed, effect, context).state.floatingEffects shouldBe changed.floatingEffects
        val choice = context.copy(pipeline = PipelineState(chosenValues = mapOf("type" to "Shade")))
        val result = executor.execute(changed, effect, choice)
        result.state.floatingEffects.last().effect.affectedEntities shouldBe setOf(source)
    }
})

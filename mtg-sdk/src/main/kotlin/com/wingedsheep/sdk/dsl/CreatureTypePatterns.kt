package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.PipelineBuilder.Companion.namedPattern
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.YouControlMostOfChosenType
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ChooseCreatureTypeEffect
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.effects.SetCreatureSubtypesEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * Creature type choices and the group effects that use them.
 */
object CreatureTypePatterns {

    fun chooseCreatureTypeRevealTop(): CompositeEffect = namedPattern {
        run(ChooseCreatureTypeEffect)
        val top = gather(CardSource.TopOfLibrary(1), revealed = true, name = "topCard")
        val (matched, unmatched) = selectAllSplit(
            top, GameObjectFilter.Creature, matchChosenCreatureType = true,
            name = "matched", remainderName = "unmatched"
        )
        toHand(matched)
        toGraveyard(unmatched)
    }

    private fun PipelineBuilder.chooseType(excluded: List<String> = emptyList(), name: String = "chosenCreatureType") =
        chooseOption(OptionType.CREATURE_TYPE, excludedOptions = excluded, name = name)

    fun chooseCreatureTypeModifyStats(
        powerModifier: DynamicAmount,
        toughnessModifier: DynamicAmount,
        duration: Duration = Duration.EndOfTurn,
        grantKeyword: Keyword? = null
    ): CompositeEffect = namedPattern {
        val creatures = GroupFilter.ChosenSubtypeCreatures(chooseType())
        val effect = if (grantKeyword == null) {
            GroupPatterns.modifyStatsForAll(powerModifier, toughnessModifier, creatures, duration)
        } else {
            GroupPatterns.pumpAndGrantToAll(powerModifier, toughnessModifier, grantKeyword, creatures, duration)
        }
        run(effect)
    }

    fun chooseCreatureTypeUntap(): CompositeEffect = namedPattern {
        val type = chooseType(name = "chosenType")
        run(GroupPatterns.untapGroup(GroupFilter(GameObjectFilter.Creature.withSubtypeFromVariable(type))))
    }

    fun becomeChosenTypeAllCreatures(
        excludedTypes: List<String> = emptyList(),
        controllerOnly: Boolean = false,
        duration: Duration = Duration.EndOfTurn
    ): CompositeEffect = namedPattern {
        val type = chooseType(excludedTypes)
        val filter = if (controllerOnly) GroupFilter.AllCreaturesYouControl else GroupFilter.AllCreatures
        run(Effects.ForEachInGroup(filter) { creature ->
            SetCreatureSubtypesEffect(fromChosenValueKey = type.key, target = creature, duration = duration)
        })
    }

    fun chooseCreatureTypeGainControl(
        duration: Duration = Duration.Permanent
    ): CompositeEffect = namedPattern {
        val type = chooseType()
        run(Effects.If(
            condition = YouControlMostOfChosenType(type.key),
            then = GroupPatterns.gainControlOfGroup(GroupFilter.ChosenSubtypeCreatures(type), duration)
        ))
    }

    fun destroyAllSharingTypeWithSacrificed(
        noRegenerate: Boolean = false
    ): CompositeEffect = namedPattern {
        val creatures = gather(GameObjectFilter.Creature, name = "sharingType_gathered")
        val shared = filter(creatures, CollectionFilter.SharesSubtypeWithSacrificed, name = "sharingType_filtered")
        destroy(shared, noRegenerate)
    }
}

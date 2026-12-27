package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ScaleUp = card("Scale Up") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Until end of turn, target creature you control becomes a green Wurm with base power and toughness 6/4.\n" +
        "Overload {4}{G}{G} (You may cast this spell for its overload cost. If you do, change \"target\" in its text to \"each.\")"

    keywordAbility(KeywordAbility.overload("{4}{G}{G}"))

    spell {
        fun scaleUp(creature: EffectTarget) =
            Effects.SetCreatureSubtypes(setOf("Wurm"), creature, Duration.EndOfTurn) then
                Effects.ChangeColor(creature, setOf(Color.GREEN)) then
                Effects.SetBasePowerAndToughness(6, 4, creature)

        val creature = target(TargetFilter.CreatureYouControl)
        effect = scaleUp(creature)
        overloadEffect = Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, scaleUp(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "179"
        artist = "Suzanne Helmigh"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f2d9bae-2753-486c-be79-2438208ac353.jpg?1783933093"
        ruling("2019-06-14", "Scale Up overwrites all previous effects that set the affected creatures' color, creature types, power, and/or toughness to specific values. Other effects that set these characteristics to specific values that start to apply after Scale Up resolves will overwrite that part of the effect.")
        ruling("2019-06-14", "The affected creatures don't lose any abilities when they become Wurms.")
        ruling("2019-06-14", "Effects that modify the affected creatures' power or toughness (such as the effects of Force of Virtue or Giant Growth) will apply no matter when they started to take effect. The same is true for counters that change the creatures' power or toughness (such as +1/+1 counters).")
        ruling("2024-01-12", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as an overload cost), add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-01-12", "If you are instructed to cast a spell with overload \"without paying its mana cost,\" you can't choose to pay its overload cost instead.")
        ruling("2024-01-12", "If you don't pay the overload cost of a spell with overload, that spell will have a single target. If you pay the overload cost, the spell won't have any targets.")
        ruling("2024-01-12", "Because a spell with overload doesn't target when its overload cost is paid, it may affect permanents with hexproof or with protection from the appropriate color.")
    }
}

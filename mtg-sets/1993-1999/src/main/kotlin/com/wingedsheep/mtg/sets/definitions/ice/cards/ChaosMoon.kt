package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceLandManaColor
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChaosMoon = card("Chaos Moon") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each upkeep, count the number of permanents. If the number is odd, until end " +
        "of turn, red creatures get +1/+1 and whenever a player taps a Mountain for mana, that player adds " +
        "an additional {R}. If the number is even, until end of turn, red creatures get -1/-1 and if a " +
        "player taps a Mountain for mana, that Mountain produces colorless mana instead of any other type."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.If(
            condition = Conditions.AmountIsOdd(DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Permanent).count()),
            then = Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.withColor(Color.RED)),
                Effects.ModifyStats(1, 1, EffectTarget.IterationEntity)
            ) then Effects.GrantStaticAbility(
                AdditionalManaOnSourceTap(GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN), color = Color.RED),
                EffectTarget.Controller
            ),
            otherwise = Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.withColor(Color.RED)),
                Effects.ModifyStats(-1, -1, EffectTarget.IterationEntity)
            ) then Effects.GrantStaticAbility(
                ReplaceLandManaColor(GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN), produces = ManaSymbol.Colorless),
                EffectTarget.Controller
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "179"
        artist = "Drew Tucker"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aae0543f-7f8b-4327-b735-ac21244e9936.jpg?1783947491"
        ruling("2006-05-01", "In Two-Headed Giant, triggers only once per upkeep, not once for each player.")
    }
}

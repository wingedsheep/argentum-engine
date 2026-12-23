package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BattleFrenzy = card("Battle Frenzy") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Green creatures you control get +1/+1 until end of turn.\n" +
        "Nongreen creatures you control get +1/+0 until end of turn."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl().withColor(Color.GREEN)),
            Effects.ModifyStats(1, 1, EffectTarget.IterationEntity)
        ) then Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl().notColor(Color.GREEN)),
            Effects.ModifyStats(1, 0, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "175"
        artist = "Brian Snõddy"
        flavorText = "\"One day you, too, shall drink the blood of your foes. It is something to look forward to.\"\n—Toothlicker Harj, Orcish Captain"
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a85ae675-56ca-4a00-83d2-ee035f33d6d1.jpg?1783947492"
    }
}

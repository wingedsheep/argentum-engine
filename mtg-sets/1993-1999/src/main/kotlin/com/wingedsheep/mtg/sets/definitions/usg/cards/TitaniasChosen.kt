package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TitaniasChosen = card("Titania's Chosen") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Archer"
    power = 1
    toughness = 1
    oracleText = "Whenever a player casts a green spell, put a +1/+1 counter on this creature."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.Any.withColor(Color.GREEN))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "277"
        artist = "Mark Zug"
        flavorText = "\"What do a hero and an arrow have in common? In times of war are many more made.\"\n—Elvish riddle"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9450340-2c29-4573-8da2-0d3cae9759c1.jpg?1783946311"
    }
}

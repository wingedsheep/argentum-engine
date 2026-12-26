package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DeathPitOffering = card("Death Pit Offering") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, sacrifice all creatures you control.\n" +
        "Creatures you control get +2/+2."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.SacrificeAll(GameObjectFilter.Creature.youControl())
    }

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "Pete Venters"
        flavorText = "\"Kill them all and feed them to the new recruits.\"\n—Crovax"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/6223e583-8ef6-4d93-8ed0-3ccf4488f166.jpg?1783945829"
    }
}

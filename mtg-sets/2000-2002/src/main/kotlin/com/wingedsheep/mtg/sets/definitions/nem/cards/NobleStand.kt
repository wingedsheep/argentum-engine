package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val NobleStand = card("Noble Stand") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control blocks, you gain 2 life."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).blocks()
        effect = Effects.GainLife(2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "14"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        flavorText = "Soldiers will always endanger their lives to defend many other lives."
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f53ab12-7c16-43b1-b9f9-a5e523cf431b.jpg?1783945843"
        ruling("2004-10-04", "Triggers once per creature you have that blocks. Does not trigger multiple times when a single creature blocks more than one attacker.")
    }
}

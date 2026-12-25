package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.CantBlockUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Wirecat = card("Wirecat") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Cat"
    power = 4
    toughness = 3
    oracleText = "This creature can't attack or block if an enchantment is on the battlefield."

    staticAbility {
        ability = CantAttackUnless(Conditions.Not(Conditions.AnyPlayerControls(GameObjectFilter.Enchantment)))
    }

    staticAbility {
        ability = CantBlockUnless(Conditions.Not(Conditions.AnyPlayerControls(GameObjectFilter.Enchantment)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "317"
        artist = "Michael Sutfin"
        flavorText = "Its purr is the sound of iron filings sliding down satin."
        imageUri = "https://cards.scryfall.io/normal/front/6/3/6333d686-58ec-4360-8929-9f7302f9a09c.jpg?1783946301"
    }
}

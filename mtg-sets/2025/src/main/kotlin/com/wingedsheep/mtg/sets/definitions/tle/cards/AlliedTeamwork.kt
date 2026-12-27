package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AlliedTeamwork = card("Allied Teamwork") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, create a 1/1 white Ally creature token.\n" +
        "Allies you control get +1/+1."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(1, 1, setOf(Color.WHITE), setOf("Ally"), count = 1)
    }

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Permanent.withSubtype("Ally").youControl()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "213"
        artist = "Gemi"
        flavorText = "Jet's Freedom Fighters are a dangerous band whose strength lies in three things: their purpose, their numbers, and their bond."
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a347283-eb16-4339-945e-316a5ce9e2c5.jpg?1783904787"
    }
}

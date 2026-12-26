package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GladeGnarr = card("Glade Gnarr") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 4
    toughness = 4
    oracleText = "Whenever a player casts a blue spell, this creature gets +2/+2 until end of turn."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.Any.withColor(Color.BLUE))
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "78"
        artist = "Daren Bader"
        flavorText = "Long thought merely a legend, the appearance of the gnarr was seen by the defenders as a sign of good luck."
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee38eeae-918b-4d19-b37a-175ac5db37a4.jpg?1783945341"
    }
}

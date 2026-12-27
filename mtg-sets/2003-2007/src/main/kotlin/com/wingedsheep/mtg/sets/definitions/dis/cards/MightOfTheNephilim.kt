package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MightOfTheNephilim = card("Might of the Nephilim") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature gets +2/+2 until end of turn for each of its colors."

    spell {
        val creature = target(TargetFilter.Creature)
        val bonus = DynamicAmounts.colorCountOf(creature) * 2
        effect = Effects.ModifyStats(bonus, bonus, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "88"
        artist = "Paolo Parente"
        flavorText = "\"Send a runner to Tin Street, and tell 'em the delivery has been . . . uh . . . held up.\"\n—Bonmod, caravan rear guard"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca5c4a29-0650-4b9e-af6b-39bee19167ad.jpg?1783943412"
    }
}

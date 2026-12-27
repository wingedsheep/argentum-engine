package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val EelHounds = card("Eel-Hounds") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Fish Dog"
    power = 4
    toughness = 2
    oracleText = "Trample (This creature can deal excess combat damage to the player it's attacking.)\n" +
        "Whenever this creature attacks, another target creature you control gets +2/+2 and gains trample " +
        "until end of turn."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.CreatureYouControl.other())
        effect = Effects.ModifyStats(2, 2, t) then Effects.GrantKeyword(Keyword.TRAMPLE, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "250"
        artist = "Miho Midorikawa"
        flavorText = "\"Nothing runs faster over land or swims quicker than a giant eel-hound.\"\n—Master Piandao"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05a50445-6d0f-423d-b27b-b2b0611f85d5.jpg?1783904774"
    }
}

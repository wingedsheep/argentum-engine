package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TriceratonRegenta = card("Triceraton Regenta") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Dinosaur Noble"
    power = 2
    toughness = 3
    oracleText = "Vigilance (Attacking doesn't cause this creature to tap.)\n" +
        "Whenever this creature attacks, untap up to one other target creature."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.OtherCreature, optional = true)
        effect = Effects.Untap(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "105"
        artist = "Leanna Crossan"
        flavorText = "\"I am meant to be the Triceraton Regenta, so I must fulfill my destiny and avenge my mother's death!\"\n—Seri"
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60e9e931-6e64-439f-9513-c64cf17047f5.jpg?1783904140"
    }
}

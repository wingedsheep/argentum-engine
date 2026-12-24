package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PhotonLadyOfLight = card("Photon, Lady of Light") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Hero"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever Photon attacks, exile up to one other target creature you control, then return that card " +
        "to the battlefield under its owner's control."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.CreatureYouControl.other(), optional = true)
        effect = Effects.Exile(t) then Effects.Move(t, Zone.BATTLEFIELD)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "606"
        artist = "Diego Gisbert"
        flavorText = "In the darkest times, she shines brightest."
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa755966-0b96-4747-ba1f-26182d265335.jpg?1783903079"
    }
}

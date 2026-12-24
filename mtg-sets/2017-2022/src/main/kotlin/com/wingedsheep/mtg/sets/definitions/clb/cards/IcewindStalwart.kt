package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val IcewindStalwart = card("Icewind Stalwart") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Tiefling Warrior"
    power = 3
    toughness = 3
    oracleText = "Protection Fighting Style — When this creature enters, exile up to one target non-Warrior " +
        "creature you control, then return it to the battlefield under its owner's control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureYouControl.notSubtype(Subtype("Warrior")), optional = true)
        effect = Effects.Exile(t) then Effects.Move(t, Zone.BATTLEFIELD)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "27"
        artist = "Marcela Medeiros"
        flavorText = "\"Get behind my shield!\""
        imageUri = "https://cards.scryfall.io/normal/front/a/e/aeb153e2-345d-4993-9f2d-f0d0ddfbc8a7.jpg?1783922810"
        ruling("2022-06-10", "If a token is exiled this way, it will cease to exist and won't return to the battlefield.")
        ruling("2022-06-10", "When the card returns to the battlefield, it will be a new object with no connection to the card that was exiled. Auras attached to the exiled creature will be put into their owners' graveyards. Any Equipment will become unattached and remain on the battlefield. Any counters on the exiled creature will cease to exist.")
    }
}

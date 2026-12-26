package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Donate = card("Donate") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Target player gains control of target permanent you control."

    spell {
        val player = target(Targets.Player)
        val permanent = target(TargetFilter.PermanentYouControl)
        effect = Effects.GiveControl(permanent = permanent, newController = player)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Jeff Miracola"
        flavorText = "Campus pranksters initiate new students with the old \"beeble bomb\" routine."
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f6d8ce9-f8c8-45ad-b74c-97fba0e2982e.jpg?1783946080"
        ruling("2004-10-04", "If you Donate an Aura, it stays where it is, but the targeted player now controls it.")
    }
}

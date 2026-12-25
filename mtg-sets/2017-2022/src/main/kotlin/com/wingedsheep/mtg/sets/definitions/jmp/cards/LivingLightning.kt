package com.wingedsheep.mtg.sets.definitions.jmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LivingLightning = card("Living Lightning") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Shaman"
    power = 3
    toughness = 2
    oracleText = "When this creature dies, return target instant or sorcery card from your graveyard to your hand."

    triggeredAbility {
        trigger = Triggers.self.dies()
        val t = target(TargetFilter.InstantOrSorceryInYourGraveyard)
        effect = Effects.ReturnToHandFromGraveyard(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "23"
        artist = "Caio Monteiro"
        flavorText = "Not all storms come from the sky."
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e84379a-369e-4a9f-8c8b-bf47ab524c4e.jpg?1783930503"
        ruling("2020-06-23", "If an instant or sorcery spell you own causes Living Lightning to die, its ability can target that instant or sorcery card in your graveyard.")
    }
}

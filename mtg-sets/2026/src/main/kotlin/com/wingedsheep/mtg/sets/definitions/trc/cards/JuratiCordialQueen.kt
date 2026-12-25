package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val JuratiCordialQueen = card("Jurati, Cordial Queen") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Artifact Creature — Borg Scientist"
    power = 3
    toughness = 3
    oracleText = "Whenever one or more artifact creatures you control deal combat damage to a player, create a " +
        "token that's a copy of target artifact token you control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.ArtifactCreature.youControl()).dealsCombatDamage(Recipient.AnyPlayer, batch = true)
        val t = target(TargetFilter(GameObjectFilter.Artifact.token().youControl()))
        effect = Effects.CreateTokenCopyOfTarget(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "95"
        artist = "Martina Fačková"
        flavorText = "\"I assume a lecture on the futility of resistance is not going to be necessary.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/9/8983cc30-d377-4c02-bc53-74e84b41513c.jpg?1793021010"
        ruling("2026-10-07", "If the target token had any \"When [this artifact] enters\" abilities, the new token also has those abilities, and they'll trigger when it's created. Similarly, any \"As [this artifact] enters\" or \"[This artifact] enters with\" abilities that the token has copied will also work.")
        ruling("2026-10-07", "The token copies the original characteristics of the target token as stated by the effect that created it (unless that token is copying something else; see below). It doesn't copy whether that token is tapped or untapped, whether it has any counters on it, or any Auras or Equipment attached to it, or any non-copy effects that have changed its types, color, power and toughness, and so on.")
        ruling("2026-10-07", "If the original token is copying something else, then the new token enters as whatever that token copied. If it's copying something with {X} in its mana cost, X is 0.")
    }
}

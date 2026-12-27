package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val AprilONeilHumanElement = card("April O'Neil, Human Element") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Detective"
    power = 2
    toughness = 5
    oracleText = "Whenever a player casts an artifact, instant, or sorcery spell, you create a Mutagen token. (It's an artifact with \"{1}, {T}, Sacrifice this token: Put a +1/+1 counter on target creature. Activate only as a sorcery.\")"

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.Artifact or GameObjectFilter.InstantOrSorcery)
        effect = Effects.CreateMutagenToken()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "107"
        artist = "Fahmi Fauzi"
        flavorText = "\"If you steal mutagen that doesn't exist from aliens that also don't exist, it's not really theft. More like creative writing!\""
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd6d7bba-2de4-49fe-8e07-a7c00c6bfc96.jpg?1783904139"
        ruling("2026-01-27", "April's ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered or otherwise leaves the stack.")
        ruling("2026-01-27", "Some spells and abilities that create Mutagen tokens require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. The Mutagen token won't be created.")
        ruling("2026-01-27", "Mutagen tokens are a kind of predefined token. Each one is a colorless artifact with the artifact subtype Mutagen and the ability \"{1}, {T}, Sacrifice this token: Put a +1/+1 counter on target creature. Activate only as a sorcery.\"")
    }
}

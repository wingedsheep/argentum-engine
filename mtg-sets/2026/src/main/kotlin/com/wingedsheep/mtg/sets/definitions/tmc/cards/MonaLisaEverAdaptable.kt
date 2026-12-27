package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val MonaLisaEverAdaptable = card("Mona Lisa, Ever Adaptable") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Lizard Mutant"
    power = 4
    toughness = 4
    oracleText = "Whenever a player casts a creature spell, you create a Mutagen token. (It's an artifact with \"{1}, {T}, Sacrifice this token: Put a +1/+1 counter on target creature. Activate only as a sorcery.\")"

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.Creature)
        effect = Effects.CreateMutagenToken()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "126"
        artist = "April Prime"
        flavorText = "\"Being surrounded by a little chaos is normally my little happy place, but . . .\""
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41f1503b-b056-4f7c-94a1-1e6d78eb209b.jpg?1783904134"
        ruling("2026-01-27", "Mutagen tokens are a kind of predefined token. Each one is a colorless artifact with the artifact subtype Mutagen and the ability \"{1}, {T}, Sacrifice this token: Put a +1/+1 counter on target creature. Activate only as a sorcery.\"")
        ruling("2026-01-27", "Mona Lisa's ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered or otherwise leaves the stack.")
        ruling("2026-01-27", "Some spells and abilities that create Mutagen tokens require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. The Mutagen token won't be created.")
    }
}

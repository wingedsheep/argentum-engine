package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val EmergencyRegeneration = card("Emergency Regeneration") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Artifacts you control gain hexproof and indestructible until end of turn."

    spell {
        effect = Patterns.Group.grantKeywordToAll(Keyword.HEXPROOF, GroupFilter(GameObjectFilter.Artifact.youControl())) then
            Patterns.Group.grantKeywordToAll(Keyword.INDESTRUCTIBLE, GroupFilter(GameObjectFilter.Artifact.youControl()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Grant Griffin"
        flavorText = "With implants and nanoprobes able to seal off systems and manufacture replacement parts, a Borg drone can endure damage that would be lethal to its constituent species."
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d46d512e-b4c1-42df-9945-c5ba4e2d339f.jpg?1793020844"
    }
}

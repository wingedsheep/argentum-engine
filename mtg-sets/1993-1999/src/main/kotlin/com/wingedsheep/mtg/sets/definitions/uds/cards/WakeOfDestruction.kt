package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val WakeOfDestruction = card("Wake of Destruction") {
    manaCost = "{3}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Destroy target land and all other lands with the same name as that land."

    spell {
        val t = target(TargetFilter.Land)
        effect = Effects.Pipeline {
            // A nameless land still counts as the original target.
            val original = GameObjectFilter.Land.withStatePredicate(StatePredicate.IsEntity(t))
            destroy(gather(GameObjectFilter.Land.sharingNameWith(t) or original))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "99"
        artist = "Todd Lockwood"
        flavorText = "Land charred black, rivers boiled,\nCrops and wells alike despoiled, Mountains leveled, forests felled—\nFootprints of the beasts of Keld."
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c070f12-0342-48d5-ab0e-4fc4701c3669.jpg?1783946064"
        ruling("2004-10-04", "Only looks at the card name, so it will not destroy lands that just share the destroyed land’s type.")
    }
}

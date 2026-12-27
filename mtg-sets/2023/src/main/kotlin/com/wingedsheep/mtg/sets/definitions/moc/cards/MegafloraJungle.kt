package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MegafloraJungle = card("Megaflora Jungle") {
    colorIdentity = ""
    typeLine = "Plane — Gargantikar"
    oracleText = "Each creature with mana value 2 or less gets +2/+2.\nWhenever chaos ensues, create a 1/1 green Insect creature token with flying named Butterfly."

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter(GameObjectFilter.Creature.manaValueAtMost(2)))
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.CreateToken(
            1, 1, setOf(Color.GREEN), setOf("Insect"), setOf(Keyword.FLYING), name = "Butterfly",
            imageUri = "https://cards.scryfall.io/normal/front/d/7/d7636957-f183-4f58-87a6-056cde657114.jpg?1783916646"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/53f91325-e95a-4b68-9491-4249c2e940b4.jpg?1783917267"
    }
}

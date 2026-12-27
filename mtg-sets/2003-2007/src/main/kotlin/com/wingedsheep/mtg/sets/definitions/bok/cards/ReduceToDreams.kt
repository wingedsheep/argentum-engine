package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ReduceToDreams = card("Reduce to Dreams") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Return all artifacts and enchantments to their owners' hands."

    spell {
        effect = Patterns.Group.returnAllToHand(GroupFilter(GameObjectFilter.ArtifactOrEnchantment))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Daren Bader"
        flavorText = "\"This world is a dream. We cling to our toys like children, but sooner or later we must learn to live without them.\"\n—Sensei Hisoka"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10962b1b-4039-4d8a-88e0-fc67537920a9.jpg?1783944204"
    }
}

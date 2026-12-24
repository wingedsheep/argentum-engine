package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val TimelyWard = card("Timely Ward") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "You may cast this spell as though it had flash if it targets a commander.\n" +
        "Enchant creature\n" +
        "Enchanted creature has indestructible."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    conditionalFlash = Conditions.TargetMatchesFilter(GameObjectFilter.Creature.commander())

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, Filters.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "363"
        artist = "Matt Stewart"
        flavorText = "Behind every general who leads from the front is a nervous mage with a spell at the ready."
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5de08a92-9b60-4672-9f3b-3ceb53ca82ca.jpg?1783928736"
    }
}

package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val LlanowarDruid = card("Llanowar Druid") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid"
    power = 1
    toughness = 2
    oracleText = "{T}, Sacrifice this creature: Untap all Forests."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        effect = Patterns.Group.untapGroup(GroupFilter(GameObjectFilter.Land.withSubtype(Subtype.FOREST)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "133"
        artist = "Pete Venters"
        flavorText = "\"This forest means more to the druids than their own kin. The loss of a tree is like the loss of a child.\"\n—Mirri of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ffad279c-762a-42cf-ac20-f4e48734c194.jpg?1783946719"
        ruling("2008-04-01", "Llanowar Druid’s ability untaps all Forests on the battlefield, not just the ones you control.")
    }
}

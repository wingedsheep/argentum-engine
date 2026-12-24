package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CrystallineSliver = card("Crystalline Sliver") {
    manaCost = "{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Sliver"
    power = 2
    toughness = 2
    oracleText = "All Slivers have shroud. (They can't be the targets of spells or abilities.)"

    staticAbility {
        ability = GrantKeyword(Keyword.SHROUD, GroupFilter(GameObjectFilter.Permanent.withSubtype("Sliver")))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "127"
        artist = "Allen Williams"
        flavorText = "Bred as living shields, these slivers have proven unruly—they know they cannot be caught."
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06551990-713c-4b8b-bebb-4e849babb5bb.jpg?1783946544"
        ruling("2004-10-04", "The ability only applies while this card is on the battlefield.")
        ruling("2013-07-01", "Abilities that Slivers grant, as well as power/toughness boosts, are cumulative. However, for some abilities, like flying, having more than one instance of the ability doesn’t provide any additional benefit.")
        ruling("2013-07-01", "If the creature type of a Sliver changes so it’s no longer a Sliver, it will no longer be affected by its own ability. Its ability will continue to affect other Sliver creatures.")
    }
}

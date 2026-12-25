package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/** One printed ability spanning the ability and power/toughness layers, so both parts share one affected set. */
val LovisaColdeyes = card("Lovisa Coldeyes") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human"
    power = 3
    toughness = 3
    oracleText = "Each creature that's a Barbarian, a Warrior, or a Berserker gets +2/+2 and has haste."

    val horde = GroupFilter(GameObjectFilter.Creature.withAnySubtype("Barbarian", "Warrior", "Berserker"))
    staticAbility {
        ability = CompositeStaticAbility(
            listOf(
                ModifyStats(2, 2, horde),
                GrantKeyword(Keyword.HASTE, horde)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "90"
        artist = "Brian Snõddy"
        flavorText = "\"I lead my horde to the northwest. I won't return until the ice wizards fall and their fiendish contraptions are crushed!\""
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b11bdd7d-0b85-4b63-89c9-9e865c680bd4.jpg?1783943338"
        ruling("2006-07-15", "Each creature with at least one of those subtypes gets +2/+2 from Lovisa Coldeyes’ ability, regardless of how many of those subtypes it has. For example, a 3/3 Mistform Ultimus would become 5/5, not 9/9.")
    }
}

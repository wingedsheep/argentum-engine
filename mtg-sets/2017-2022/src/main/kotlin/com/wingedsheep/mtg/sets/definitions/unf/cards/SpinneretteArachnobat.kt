package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats

val SpinneretteArachnobat = card("Spinnerette, Arachnobat") {
    manaCost = "{3}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Spider Performer"
    power = 2
    toughness = 4
    oracleText = "Reach\n" +
        "When Spinnerette enters, open an Attraction.\n" +
        "As long as you control three or more Attractions, Spinnerette gets +2/+0 and has menace."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.OpenAttraction()
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(2, 0, Filters.Self),
            condition = Conditions.YouControlAtLeast(3, GameObjectFilter.Permanent.withSubtype("Attraction"))
        )
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.MENACE, Filters.Self),
            condition = Conditions.YouControlAtLeast(3, GameObjectFilter.Permanent.withSubtype("Attraction"))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "180"
        artist = "Alexander Mokhov"
        flavorText = "High-wire injuries are down 95%. Spider-related injuries are up 3000%."
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24a92336-2ed7-4496-9476-9fe3368bbdfd.jpg?1783920537"
    }
}

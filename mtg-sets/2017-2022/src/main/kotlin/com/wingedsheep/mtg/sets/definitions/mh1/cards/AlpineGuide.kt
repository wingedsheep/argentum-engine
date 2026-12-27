package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val AlpineGuide = card("Alpine Guide") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Snow Creature — Human Scout"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, you may search your library for a Mountain card, put that card onto the battlefield tapped, then shuffle.\n" +
        "This creature attacks each combat if able.\n" +
        "When this creature leaves the battlefield, sacrifice a Mountain."

    triggeredAbility {
        trigger = Triggers.self.enters()
        optional = true
        effect = Patterns.Library.searchLibrary(GameObjectFilter.Land.withSubtype("Mountain"), 1, SearchDestination.BATTLEFIELD, entersTapped = true)
    }

    staticAbility {
        ability = MustAttack()
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.SacrificeOwn(GameObjectFilter.Land.withSubtype("Mountain"))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "117"
        artist = "Wayne Reynolds"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e54423c1-ebea-4b5c-b563-1d14c104eb91.jpg?1783933117"
        ruling("2019-06-14", "If Alpine Guide can't attack for any reason (such as being tapped or having come under a player's control that turn), then it doesn't attack. If there's a cost associated with having it attack, its controller isn't forced to pay that cost, so it doesn't have to attack in that case either.")
    }
}

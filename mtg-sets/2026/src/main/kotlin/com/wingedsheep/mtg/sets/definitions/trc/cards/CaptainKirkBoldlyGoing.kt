package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CaptainKirkBoldlyGoing = card("Captain Kirk, Boldly Going") {
    manaCost = "{1}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Human Officer"
    power = 3
    toughness = 4
    oracleText = "Vigilance\n" +
        "Spacecraft creatures you control get +3/+3.\n" +
        "Whenever Captain Kirk enters or attacks, search your library and/or graveyard for a basic land " +
        "card or a card named Starship Enterprise, reveal it, and put it into your hand. If you search " +
        "your library this way, shuffle."

    keywords(Keyword.VIGILANCE)

    staticAbility {
        ability = ModifyStats(3, 3, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Spacecraft")))
    }

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Patterns.Library.searchLibraryAndOrGraveyard(
            filter = GameObjectFilter.BasicLand or GameObjectFilter.Any.named("Starship Enterprise"),
            destination = SearchDestination.HAND,
            reveal = true,
            optional = true
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "85"
        artist = "Josh Newton"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b5d9bd2-cc78-4c30-b6ee-65b76c60a588.jpg?1794300042"
    }
}

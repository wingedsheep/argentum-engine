package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SearchForDagger = card("Search for Dagger") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever your commander enters or attacks, look at the top six cards of your library. You may " +
        "reveal a legendary creature card from among them and put it into your hand. Put the rest on the " +
        "bottom of your library in a random order."

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.a(GameObjectFilter.Any.commander().ownedByYou()).enters(),
            Triggers.a(GameObjectFilter.Any.commander().ownedByYou()).attacks()
        )
        effect = Patterns.Library.lookAtTopRevealMatchingToHand(
            6, GameObjectFilter.Creature.legendary(),
            "You may reveal a legendary creature card and put it into your hand"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "459"
        artist = "Erion Makuo"
        flavorText = "\"Dagger is more important to me than anything else.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9adaef20-1d82-4941-b4bb-a037cf3d63db.jpg?1783904653"
    }
}

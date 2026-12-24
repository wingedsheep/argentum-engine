package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val BuckyBarnesEagerAlly = card("Bucky Barnes, Eager Ally") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Soldier Hero"
    power = 2
    toughness = 2
    oracleText = "Vigilance\n" +
        "When Bucky Barnes dies, look at the top four cards of your library. You may reveal an Equipment, " +
        "Hero, or Soldier card from among them and put it into your hand. Put the rest on the bottom of " +
        "your library in a random order."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Patterns.Library.lookAtTopRevealMatchingToHand(
            4, GameObjectFilter.Any.withSubtype("Equipment") or GameObjectFilter.Any.withSubtype("Hero") or GameObjectFilter.Any.withSubtype("Soldier"),
            "You may reveal an Equipment, Hero, or Soldier card and put it into your hand"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "586"
        artist = "Dan Brereton"
        flavorText = "\"Yes sir, Cap! I won't let you down.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58a6ca84-64b8-4137-b3ce-9540b6dfa162.jpg?1783903086"
    }
}

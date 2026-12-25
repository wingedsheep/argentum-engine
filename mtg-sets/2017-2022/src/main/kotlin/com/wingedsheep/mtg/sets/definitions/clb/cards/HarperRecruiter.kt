package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val HarperRecruiter = card("Harper Recruiter") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Warrior"
    power = 3
    toughness = 1
    oracleText = "Flying\n" +
        "Whenever this creature attacks, look at the top four cards of your library. You may reveal a " +
        "Cleric card, a Rogue card, a Warrior card, and/or a Wizard card from among them and put those " +
        "cards into your hand. Put the rest on the bottom of your library in a random order."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(4), Player.You))
            val cleric = chooseUpTo(1, cards, filter = GameObjectFilter.Any.withSubtype("Cleric"))
            val rogue = chooseUpTo(1, cards, filter = GameObjectFilter.Any.withSubtype("Rogue"))
            val warrior = chooseUpTo(1, cards, filter = GameObjectFilter.Any.withSubtype("Warrior"))
            val wizard = chooseUpTo(1, cards, filter = GameObjectFilter.Any.withSubtype("Wizard"))
            toHand(cleric, revealed = true)
            toHand(rogue, revealed = true)
            toHand(warrior, revealed = true)
            toHand(wizard, revealed = true)
            toLibraryBottom(exclude(exclude(exclude(exclude(cards, cleric), rogue), warrior), wizard), order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "609"
        artist = "Ernanda Souza"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/7166157a-cea9-4dd8-8bac-c3790da6a942.jpg?1783922543"
    }
}

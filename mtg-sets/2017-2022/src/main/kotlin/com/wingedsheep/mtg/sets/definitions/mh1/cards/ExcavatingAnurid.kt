package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ExcavatingAnurid = card("Excavating Anurid") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Frog Beast"
    power = 4
    toughness = 4
    oracleText = "When this creature enters, you may sacrifice a land. If you do, draw a card.\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, this creature gets +1/+1 and has vigilance."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.MayPay(Effects.SacrificeOwn(GameObjectFilter.Land), Effects.DrawCards(1))
    }

    staticAbility {
        condition = Conditions.CardsInGraveyardAtLeast(7)
        ability = ModifyStats(1, 1, GroupFilter.source())
    }

    staticAbility {
        condition = Conditions.CardsInGraveyardAtLeast(7)
        ability = GrantKeyword(Keyword.VIGILANCE, GroupFilter.source())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "163"
        artist = "Joe Slucher"
        flavorText = "Turg's spawn ruled long after he croaked."
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d353d315-5790-417d-adf5-270df1ff34b0.jpg?1783933099"
        ruling("2019-06-14", "While resolving Excavating Anurid’s triggered ability, you can’t sacrifice multiple lands to draw multiple cards.")
    }
}

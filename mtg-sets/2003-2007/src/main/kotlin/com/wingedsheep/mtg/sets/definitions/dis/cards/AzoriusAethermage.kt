package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val AzoriusAethermage = card("Azorius Aethermage") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "Whenever a permanent is returned to your hand, you may pay {1}. If you do, draw a card."

    triggeredAbility {
        // A permanent goes to its owner's hand, so "your hand" means one you own, whoever controlled it.
        trigger = Triggers.a(GameObjectFilter.Permanent.ownedByYou()).leaves(to = Zone.HAND)
        effect = Effects.MayPay(
            cost = Effects.PayMana("{1}"),
            then = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "104"
        artist = "Heather Hudson"
        flavorText = "In her single metasphere are bound the records of every Ætheric transaction since the time of Azor."
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b640ff8-8baa-4069-b5a9-8a4fb22a056e.jpg?1783943405"
        ruling("2006-05-01", "This ability will trigger whenever any permanent, including a token creature or Azorius Aethermage itself, is returned to your hand. It doesn't matter who controlled the permanent or if it had ever actually been in your hand before.")
    }
}

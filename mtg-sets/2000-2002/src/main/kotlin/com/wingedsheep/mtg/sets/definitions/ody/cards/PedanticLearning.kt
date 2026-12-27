package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val PedanticLearning = card("Pedantic Learning") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever a land card is put into your graveyard from your library, you may pay {1}. If you do, " +
        "draw a card."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.ownedByYou()).changesZone(from = Zone.LIBRARY, to = Zone.GRAVEYARD)
        effect = Effects.MayPay(ManaCost.parse("{1}"), Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "90"
        artist = "Heather Hudson"
        flavorText = "Even the trivial can inspire."
        imageUri = "https://cards.scryfall.io/normal/front/6/7/67445332-0b56-4fec-8dcd-bb9a87194db5.jpg?1783945259"
    }
}

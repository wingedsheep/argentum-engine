package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val EyesOfTheWatcher = card("Eyes of the Watcher") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever you cast an instant or sorcery spell, you may pay {1}. If you do, scry 2. (Look at the " +
        "top two cards of your library, then put any number of them on the bottom and the rest on top in " +
        "any order.)"

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        effect = Effects.MayPay(cost = ManaCost.parse("{1}"), then = Effects.Scry(2))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "30"
        artist = "Ron Spears"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7bb0716-e0fc-415d-8fc3-d3f5ee31e9c5.jpg?1783944405"
        ruling("2004-12-01", "You do the scrying at the end of the ability’s resolution (assuming you pay {1}).")
    }
}

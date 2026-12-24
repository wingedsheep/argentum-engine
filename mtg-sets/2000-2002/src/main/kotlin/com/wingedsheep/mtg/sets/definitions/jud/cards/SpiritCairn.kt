package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SpiritCairn = card("Spirit Cairn") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a player discards a card, you may pay {W}. If you do, create a 1/1 white Spirit creature " +
        "token with flying."

    triggeredAbility {
        trigger = Triggers.anyPlayer.discards()
        effect = Effects.MayPay(cost = ManaCost.parse("{W}"), then = Effects.CreateToken(
            count = 1, power = 1, toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Spirit"), keywords = setOf(Keyword.FLYING)
        ))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "26"
        artist = "Gary Ruddell"
        flavorText = "It marks the border between here and hereafter."
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d8baf60f-c20b-4b2f-9fe1-df008a9273c6.jpg?1783945133"
        ruling("2018-12-07", "If a player discards a card during their cleanup step due to having too many cards in hand, any appropriate abilities that trigger on discarding that card (such as Spirit Cairn’s ability) trigger. If this happens, those triggered abilities are put onto the stack and players receive priority in that cleanup step to cast spells or activate abilities (normally, no players may take actions during a cleanup step). Another cleanup step is created following that one.")
        ruling("2018-12-07", "You can’t pay {W} multiple times to create more than one token each time you resolve Spirit Cairn’s triggered ability.")
    }
}

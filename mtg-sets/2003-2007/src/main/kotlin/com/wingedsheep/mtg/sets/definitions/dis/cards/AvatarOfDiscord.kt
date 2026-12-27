package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val AvatarOfDiscord = card("Avatar of Discord") {
    manaCost = "{B/R}{B/R}{B/R}"
    colorIdentity = "BR"
    typeLine = "Creature — Avatar"
    power = 5
    toughness = 3
    oracleText = "({B/R} can be paid with either {B} or {R}.)\n" +
        "Flying\n" +
        "When this creature enters, sacrifice it unless you discard two cards."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.PayOrSuffer(cost = Costs.pay.Discard(count = 2), suffer = SacrificeSelfEffect)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "140"
        artist = "rk post"
        flavorText = "Such is the power of Rakdos that even his shadow takes on a cruel life of its own."
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06824d21-600b-44cd-8b51-0d8379cb0b47.jpg?1783943389"
    }
}

package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ChangeOfHeart = card("Change of Heart") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Buyback {3} (You may pay an additional {3} as you cast this spell. If you do, put this card into " +
        "your hand as it resolves.)\n" +
        "Target creature can't attack this turn."

    keywordAbility(KeywordAbility.buyback("{3}"))

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.CantAttack(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "3"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afaf277e-b430-4c96-880c-ae654973478c.jpg?1783946575"
        ruling("2004-10-04", "Change of Heart will not remove an already attacking creature from combat. It must be cast before attackers are declared or it won’t have any noticeable effect on the game.")
    }
}

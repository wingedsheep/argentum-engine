package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Slaughter = card("Slaughter") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Buyback—Pay 4 life. (You may pay 4 life in addition to any other costs as you cast this spell. If " +
        "you do, put this card into your hand as it resolves.)\n" +
        "Destroy target nonblack creature. It can't be regenerated."

    keywordAbility(KeywordAbility.buyback(Costs.additional.PayLife(4)))

    spell {
        val t = target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.Destroy(t, noRegenerate = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "74"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8ff06c7d-5e78-4bcf-864b-34487f6555b2.jpg?1783946516"
        ruling("2004-10-04", "You can’t pay the buyback if you have less than 4 life, even if an effect would keep you from losing for having 0 or less life.")
    }
}

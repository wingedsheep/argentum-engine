package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val ConstantMists = card("Constant Mists") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Buyback—Sacrifice a land. (You may sacrifice a land in addition to any other costs as you cast " +
        "this spell. If you do, put this card into your hand as it resolves.)\n" +
        "Prevent all combat damage that would be dealt this turn."

    keywordAbility(KeywordAbility.buyback(Costs.additional.SacrificePermanent(GameObjectFilter.Land)))

    spell {
        effect = Effects.PreventAllCombatDamage()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "104"
        artist = "Dermot Power"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97a8a5fe-0391-489b-9556-0a1bf7e1900d.jpg?1783946551"
    }
}

package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MultiversalRecruitment = card("Multiversal Recruitment") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Create a token that's a copy of target creature you control, except it isn't legendary.\n" +
        "Flashback {5}{U}{U} (You may cast this card from your graveyard for its flashback cost. Then " +
        "exile it.)"

    spell {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.CreateTokenCopyOfTarget(t, removedSupertypes = setOf(Supertype.LEGENDARY))
    }

    keywordAbility(KeywordAbility.flashback("{5}{U}{U}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "629"
        artist = "Thomas Chamberlain-Keen"
        flavorText = "\"We are Kang. We shall conquer.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9ecb06fa-2d75-4670-96e3-cd5d5e150528.jpg?1783903071"
    }
}

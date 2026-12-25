package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FantasticElasticity = card("Fantastic Elasticity") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Return target nonland permanent to its owner's hand.\n" +
        "• Return target instant or sorcery card from your graveyard to your hand.\n" +
        "Rebound (If you cast this spell from your hand, exile it as it resolves. At the beginning of your " +
        "next upkeep, you may cast this card from exile without paying its mana cost.)"

    keywords(Keyword.REBOUND)

    spell {
        modal(chooseCount = 1) {
            mode("Return target nonland permanent to its owner's hand") {
                val t = target(TargetFilter.NonlandPermanent)
                effect = Effects.ReturnToHand(t)
            }
            mode("Return target instant or sorcery card from your graveyard to your hand") {
                val t = target(TargetFilter.InstantOrSorceryInYourGraveyard)
                effect = Effects.ReturnToHandFromGraveyard(t)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Mintautas Šukys"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/35521ad2-f701-48d6-8686-537ef1f079da.jpg?1783903293"
    }
}

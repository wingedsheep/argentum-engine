package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.Player

val HintOfInsanity = card("Hint of Insanity") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player reveals their hand. That player discards all nonland cards with the same name as " +
        "another card in their hand."

    spell {
        val t = target(Targets.Player)
        effect = Effects.RevealHand(t) then Effects.ForEachPlayer(t.asPlayer, Effects.Pipeline {
            val duplicates = GameObjectFilter.Nonland.withCardPredicate(
                CardPredicate.SharesNameWithYourCard(GameObjectFilter.Any, excludeSelf = true, zone = Zone.HAND)
            )
            discard(gather(Zone.HAND, Player.You, duplicates))
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "143"
        artist = "Luca Zontini"
        flavorText = "\"Practice makes perfect, but obsession makes better.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6abaca0-7ce1-4024-adf6-ef6cc0fbcb75.jpg?1783945244"
        ruling("2014-02-01", "If you target yourself with this spell, you must reveal your entire hand to the other players just as any other player would.")
    }
}

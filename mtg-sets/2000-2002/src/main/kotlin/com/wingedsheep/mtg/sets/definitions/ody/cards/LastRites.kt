package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val LastRites = card("Last Rites") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Discard any number of cards. Target player reveals their hand, then you choose a nonland card " +
        "from it for each card discarded this way. That player discards those cards."

    spell {
        val t = target(Targets.Player)
        effect = Patterns.Hand.discardAnyNumber() then Effects.RevealHand(t) then Effects.Pipeline {
            val hand = gather(Zone.HAND, t.asPlayer, GameObjectFilter.Nonland)
            discard(chooseExactly(
                Patterns.Hand.discarded.count, hand,
                prompt = "Choose nonland cards for that player to discard"
            ), t.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "146"
        artist = "Bradley Williams"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b140a36-6686-4781-a432-cb2ef58afa81.jpg?1783945243"
    }
}

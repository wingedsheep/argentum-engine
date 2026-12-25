package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility

val CabalTherapy = card("Cabal Therapy") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Choose a nonland card name. Target player reveals their hand and discards all cards with that name.\n" +
        "Flashback—Sacrifice a creature. (You may cast this card from your graveyard for its flashback cost. Then exile it.)"

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val name = chooseCardName(pool = CardNamePool.NONLAND)
            val hand = gather(Zone.HAND, player.asPlayer)
            reveal(hand)
            val matches = selectAll(from = hand, filter = GameObjectFilter.Any.namedFromVariable(name))
            discard(matches, player.asPlayer)
        }
    }

    keywordAbility(KeywordAbility.flashback("", Costs.additional.SacrificePermanent(GameObjectFilter.Creature)))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "62"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a5df970-c6ba-4824-b8ba-67244aec2b82.jpg"
        ruling("2016-06-08", "Name the card on resolution. Nobody gets priority between naming the card, revealing the hand and discarding the matches.")
    }
}

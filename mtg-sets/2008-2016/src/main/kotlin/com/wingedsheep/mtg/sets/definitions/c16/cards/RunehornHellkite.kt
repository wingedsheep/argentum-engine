package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val RunehornHellkite = card("Runehorn Hellkite") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "{5}{R}, Exile this card from your graveyard: Each player discards their hand, then draws seven " +
        "cards."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{5}{R}"), Costs.ExileSelf)
        effect = Effects.ForEachPlayer(Player.Each, Effects.Pipeline {
            discard(gather(CardSource.FromZone(Zone.HAND, Player.You)))
        }) then Effects.ForEachPlayer(Player.Each, Effects.DrawCards(7))
        activateFromZone = Zone.GRAVEYARD
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Karl Kopinski"
        flavorText = "Inscribed with runes that predate the dragon, its horns possess their own ancient magic."
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5fd8668-900c-48d1-aac3-8355cfc0bb74.jpg?1783937087"
        ruling("2016-11-08", "If a player has no cards in hand, that player discards no cards, then draws seven cards.")
        ruling("2016-11-08", "Exiling Runehorn Hellkite from your graveyard is part of the cost of its activated ability. An opponent can't remove Runehorn Hellkite from your graveyard in response to you activating the ability.")
    }
}

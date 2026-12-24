package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val QYourIllustriousHost = card("Q, Your Illustrious Host") {
    manaCost = "{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Creature — Q"
    power = 5
    toughness = 5
    oracleText = "Tap three untapped Faeries you control: Exile cards from the top of your library until you exile " +
        "a nonland card. You may cast that card without paying its mana cost."

    activatedAbility {
        cost = Costs.TapPermanents(3, GameObjectFilter.Permanent.withSubtype("Faerie"))
        effect = Effects.Pipeline {
            val (hit, seen) = gatherUntilMatch(GameObjectFilter.Nonland)
            exile(seen)
            castOneForFree(hit)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "187"
        artist = "Alexander Gering"
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4c879981-f3a9-4da4-bf49-fb6ccea739b8.jpg?1793187660"
        ruling("2026-10-07", "If you cast a spell \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2026-10-07", "If a spell you cast has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2026-10-07", "If you choose to not cast the card, it remains in exile, along with any land cards you exiled due to Q's ability.")
        ruling("2026-10-07", "You can tap any untapped Faeries you control to activate Q's last ability, including ones you haven't controlled continuously since the beginning of your most recent turn. If Q is somehow himself a Faerie, you could even tap Q this way.")
    }
}

package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val UtromMonitor = card("Utrom Monitor") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Utrom Scientist"
    power = 3
    toughness = 3
    oracleText = "Affinity for artifacts (This spell costs {1} less to cast for each artifact you control.)\n" +
        "Flying (This creature can't be blocked except by creatures with flying or reach.)"

    keywordAbility(KeywordAbility.Affinity(CardType.ARTIFACT))

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "113"
        artist = "Leonardo Vincent (Levinky)"
        flavorText = "The utrom are a peace-minded people, up to a point. Beyond that, they are a laser-minded people."
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8ce6647c-343a-45e8-9b6e-0292ae01ec81.jpg?1783904138"
        ruling("2026-01-27", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases, then apply any cost reductions (such as affinity for artifacts). The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
    }
}

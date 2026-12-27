package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val IsaoEnlightenedBushi = card("Isao, Enlightened Bushi") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Samurai"
    power = 2
    toughness = 1
    oracleText = "This spell can't be countered.\n" +
        "Bushido 2 (Whenever this creature blocks or becomes blocked, it gets +2/+2 until end of turn.)\n" +
        "{2}: Regenerate target Samurai."

    keywordAbility(KeywordAbility.bushido(2))

    cantBeCountered = true

    activatedAbility {
        cost = Costs.Mana("{2}")
        val t = target(TargetFilter(GameObjectFilter.Permanent.withSubtype("Samurai")))
        effect = Effects.Regenerate(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "129"
        artist = "Christopher Moeller"
        flavorText = "\"I do not care if he claims no allegiance in this war. Find him, Takeno.\"\n—Lord Konda"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90334b59-73d8-4459-af59-d7a0539e2cc5.jpg?1783944184"
    }
}

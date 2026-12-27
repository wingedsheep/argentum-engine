package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantAlternativeCastingCost
import com.wingedsheep.sdk.scripting.KeywordAbility

val KentaroTheSmilingCat = card("Kentaro, the Smiling Cat") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Samurai"
    power = 2
    toughness = 1
    oracleText = "Bushido 1 (Whenever this creature blocks or becomes blocked, it gets +1/+1 until end of turn.)\n" +
        "You may pay {X} rather than pay the mana cost for Samurai spells you cast, where X is that spell's mana value."

    keywordAbility(KeywordAbility.bushido(1))

    staticAbility {
        ability = GrantAlternativeCastingCost(
            "{X}", spellFilter = GameObjectFilter.Any.withSubtype("Samurai"), payManaValue = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Donato Giancola"
        flavorText = "\"The bonds of bushido will draw the dishonored back someday, and I will be there waiting.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/d/ddcea3b3-5852-4ae1-a952-7b392564cb9d.jpg?1783944214"
        ruling("2005-02-01", "Kentaro doesn’t change when you can cast Samurai. It just makes Samurai castable for generic mana.")
        ruling("2005-02-01", "Kentaro’s ability only applies while Kentaro is on the battlefield. You have to pay for Kentaro normally. It still costs {1}{W}.")
    }
}

package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard

val EyeOfDuskmantle = card("Eye of Duskmantle") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Eye"
    power = 3
    toughness = 8
    oracleText = "Flying, lifelink\n" +
        "You may play lands and cast spells from among cards in your graveyard you've surveilled this " +
        "turn. If you cast a spell this way, you pay life equal to its mana value rather than paying its " +
        "mana cost."

    keywords(Keyword.FLYING, Keyword.LIFELINK)

    staticAbility {
        ability = MayCastFromGraveyard(
            filter = GameObjectFilter.Any.surveilledThisTurn(),
            playsLands = true,
            additionalCost = Costs.additional.PayLifeEqualToManaValueOfSpell,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Anthony Devine"
        flavorText = "Most thought the Dimir had been wiped out. This suited the Dimir perfectly."
        imageUri = "https://cards.scryfall.io/normal/front/9/0/905fa4ed-e496-43d8-9c4a-38e85d9b7651.jpg?1783913045"
        ruling("2024-02-02", "You may only cast spells this way by paying the appropriate amount of life. You may not pay their normal costs and may not pay any other alternative costs. You may still pay for additional costs, such as kicker costs. If the spell has mandatory additional costs, you must pay those.")
        ruling("2024-02-02", "If you cast a spell with {X} in its mana cost this way, the only legal choice for X is 0.")
        ruling("2024-02-02", "“Cards in your graveyard you’ve surveilled this turn” includes cards you put into your graveyard while surveilling. It does not include cards you saw while surveilling, left on top of your library, and then put into your graveyard later that turn by other means.")
    }
}

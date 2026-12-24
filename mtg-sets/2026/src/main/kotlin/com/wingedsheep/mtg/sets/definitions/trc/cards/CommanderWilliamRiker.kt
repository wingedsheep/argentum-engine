package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val CommanderWilliamRiker = card("Commander William Riker") {
    manaCost = "{1}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Human Officer"
    power = 3
    toughness = 3
    oracleText = "Vigilance, haste\n" +
        "{1}, {T}: You and target opponent each draw two cards."

    keywords(Keyword.VIGILANCE, Keyword.HASTE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val t = target(Targets.Opponent)
        effect = Effects.DrawCards(2) then Effects.DrawCards(2, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "91"
        artist = "Jake Murray"
        flavorText = "\"Without trust, there's no friendship, no closeness, none of the emotional bonds that make us who we are.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2b78058a-8434-4b0a-9c69-56c9bcdda65a.jpg?1794300011"
    }
}

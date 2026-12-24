package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player

val MikokoroCenterOfTheSea = card("Mikokoro, Center of the Sea") {
    colorIdentity = ""
    typeLine = "Legendary Land"
    oracleText = "{T}: Add {C}.\n" +
        "{2}, {T}: Each player draws a card."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.ForEachPlayer(Player.Each, Effects.DrawCards(1))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "162"
        artist = "John Avon"
        flavorText = "\"Center of the Sea, Eye of the World, Shrine of Enlightenment. Seek it for answers. Seek it for healing. Seek it and return transformed.\"\n—Scroll fragment from the ruins of Minamo"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7ef72797-328e-4303-8ffb-9686086648b8.jpg?1783944129"
    }
}

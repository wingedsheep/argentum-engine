package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.values.ManaColorSet

val PalianoTheHighCity = card("Paliano, the High City") {
    colorIdentity = ""
    typeLine = "Legendary Land"
    oracleText = "Reveal this card as you draft it. The player to your right chooses a color, you choose another color, then the player to your left chooses a third color.\n" +
        "{T}: Add one mana of any color chosen as you drafted cards named Paliano, the High City."

    draftAbility = DraftAbility.PALIANO_THE_HIGH_CITY

    activatedAbility {
        cost = Costs.Tap
        manaAbility = true
        effect = Effects.AddManaOfChoice(ManaColorSet.Drafted(DraftAbility.PALIANO_THE_HIGH_CITY))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Adam Paquette"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/eac8649b-b892-4854-8422-fd117ccac39a.jpg?1783939367"
        ruling("2014-05-29", "If you control Paliano, the High City but you didn't draft a card named Paliano, the High City, its second ability won't add mana. Notably, Paliano won't produce colorless mana.")
        ruling("2014-05-29", "The three chosen colors must be different.")
    }
}

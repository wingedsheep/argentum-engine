package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val AgentOfStromgald = card("Agent of Stromgald") {
    manaCost = "{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Human Knight"
    power = 1
    toughness = 1
    oracleText = "{R}: Add {B}."

    activatedAbility {
        manaAbility = true
        cost = Costs.Mana("{R}")
        effect = Effects.AddMana(Color.BLACK)
        description = "{R}: Add {B}."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "64a"
        artist = "Alan Rabinowitz"
        flavorText = "\"The Order of Stromgald spreads its poisonous lies from within Varchild's troops, and still she sees only visions of conquest.\"\n—Lovisa Coldeyes, Balduvian Chieftain"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a7506f8-cf09-46ca-ad80-3c398c487ae2.jpg?1783947181"
    }
}

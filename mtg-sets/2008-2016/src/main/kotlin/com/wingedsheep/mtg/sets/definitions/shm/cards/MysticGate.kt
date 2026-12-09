package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Mystic Gate
 * Land
 * {T}: Add {C}.
 * {W/U}, {T}: Add {W}{W}, {W}{U}, or {U}{U}.
 */
val MysticGate = card("Mystic Gate") {
    manaCost = ""
    colorIdentity = "WU"
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n{W/U}, {T}: Add {W}{W}, {W}{U}, or {U}{U}."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W/U}"), Costs.Tap)
        effect = Effects.AddMana(Color.WHITE, 2)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W/U}"), Costs.Tap)
        effect = Effects.AddMana(Color.WHITE) then Effects.AddMana(Color.BLUE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W/U}"), Costs.Tap)
        effect = Effects.AddMana(Color.BLUE, 2)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "277"
        artist = "Fred Fields"
        flavorText = "The gate of every kithkin doun is a cunning trap, intended to spill visitors into an oubliette from which there is no escape."
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3dfa866b-93e2-4365-91b0-f12d1f7c5395.jpg"
    }
}

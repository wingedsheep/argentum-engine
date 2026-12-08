package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Knotvine Mystic
 * {R}{G}{W}
 * Creature — Elf Druid
 * 2/2
 * {1}, {T}: Add {R}{G}{W}.
 */
val KnotvineMystic = card("Knotvine Mystic") {
    manaCost = "{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Creature — Elf Druid"
    oracleText = "{1}, {T}: Add {R}{G}{W}."
    power = 2
    toughness = 2

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.AddMana(Color.RED) then
            Effects.AddMana(Color.GREEN) then
            Effects.AddMana(Color.WHITE)
        manaAbility = true
        timing = TimingRule.ManaAbility
        description = "{1}, {T}: Add {R}{G}{W}."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "114"
        artist = "Ariel Olivetti"
        flavorText = "The elves of Naya were the last to acknowledge the massive shift of mana in their world."
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6372fa0-e9c8-45d0-a3b8-72eb191c6b26.jpg?1783942467"
    }
}

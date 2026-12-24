package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction

val ThievingVarmint = card("Thieving Varmint") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Varmint"
    power = 2
    toughness = 1
    oracleText = "Deathtouch, lifelink\n" +
        "{T}, Pay 1 life: Add two mana of any one color. Spend this mana only to cast spells you don't own."

    keywords(Keyword.DEATHTOUCH, Keyword.LIFELINK)

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.PayLife(1))
        effect = Effects.AddAnyColorMana(2, restriction = ManaRestriction.SpellsNotOwnedByCaster)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Néstor Ossandón Leal"
        flavorText = "After seeing what the varmint was doing with her pocket watch, Elsa wasn't sure she even wanted it back."
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e66d567-9f06-47c1-aa9f-f29ba5e9906a.jpg?1783911966"
        ruling("2024-04-12", "You may spend the two mana added by the last ability on the same spell you don’t own or on two different spells you don’t own.")
    }
}

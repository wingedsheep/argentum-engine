package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VeldraneOfSengir = card("Veldrane of Sengir") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Rogue"
    power = 5
    toughness = 5
    oracleText = "{1}{B}{B}: Veldrane gets -3/-0 and gains forestwalk until end of turn. (It can't be blocked as " +
        "long as defending player controls a Forest.)"

    activatedAbility {
        cost = Costs.Mana("{1}{B}{B}")
        effect = Effects.ModifyStats(-3, 0, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.FORESTWALK, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Susan Van Camp"
        flavorText = "\"Poor, foolish Veldrane. He goes wherever the Baron wills him. One day, he'll go to die.\"\n—Halina, Dwarven Trader"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe0ce7d7-d370-4ef8-b1fa-aa70b2fd5ab1.jpg?1783947287"
    }
}

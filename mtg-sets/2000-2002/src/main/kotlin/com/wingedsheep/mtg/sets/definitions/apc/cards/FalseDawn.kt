package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ReplaceColoredMana
import com.wingedsheep.sdk.scripting.SpendManaAsColor
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FalseDawn = card("False Dawn") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Until end of turn, spells and abilities you control that would add colored mana instead add that " +
        "much white mana. Until end of turn, you may spend white mana as though it were mana of any color.\n" +
        "Draw a card."

    spell {
        effect = Effects.GrantStaticAbility(
            ReplaceColoredMana(Color.WHITE), EffectTarget.Controller
        ) then Effects.GrantStaticAbility(
            SpendManaAsColor(fromColor = Color.WHITE, toColor = null), EffectTarget.Controller
        ) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Dave Dorman"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/1695e0ba-005a-4652-aea7-e1d1f9ff5d66.jpg?1783945357"
        ruling("2004-10-04", "This card’s ability does not change the color of any permanents.")
        ruling("2004-10-04", "This card’s ability does not change any lands into Plains.")
    }
}

package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Stillmoon Cavalier
 * {1}{W/B}{W/B}
 * Creature — Zombie Knight
 * 2/1
 * Protection from white and from black
 * {W/B}: This creature gains flying until end of turn.
 * {W/B}: This creature gains first strike until end of turn.
 * {W/B}{W/B}: This creature gets +1/+0 until end of turn.
 */
val StillmoonCavalier = card("Stillmoon Cavalier") {
    manaCost = "{1}{W/B}{W/B}"
    colorIdentity = "WB"
    typeLine = "Creature — Zombie Knight"
    power = 2
    toughness = 1
    oracleText = "Protection from white and from black\n" +
        "{W/B}: This creature gains flying until end of turn.\n" +
        "{W/B}: This creature gains first strike until end of turn.\n" +
        "{W/B}{W/B}: This creature gets +1/+0 until end of turn."

    keywordAbility(KeywordAbility.protectionFrom(Color.WHITE))
    keywordAbility(KeywordAbility.protectionFrom(Color.BLACK))

    activatedAbility {
        cost = Costs.Mana("{W/B}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{W/B}")
        effect = Effects.GrantKeyword(Keyword.FIRST_STRIKE, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{W/B}{W/B}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "95"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/4/0/400dc91e-96c0-49bf-b307-677d6f80f3ed.jpg"
    }
}

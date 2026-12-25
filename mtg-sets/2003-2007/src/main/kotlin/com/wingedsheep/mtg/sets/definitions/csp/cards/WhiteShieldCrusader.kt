package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * White Shield Crusader
 * {W}{W}
 * Creature — Human Knight
 * 2/1
 *
 * Protection from black
 * {W}: This creature gains flying until end of turn.
 * {W}{W}: This creature gets +1/+0 until end of turn.
 */
val WhiteShieldCrusader = card("White Shield Crusader") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    oracleText = "Protection from black\n" +
        "{W}: This creature gains flying until end of turn.\n" +
        "{W}{W}: This creature gets +1/+0 until end of turn."
    power = 2
    toughness = 1

    keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.BLACK)))

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{W}{W}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "24"
        artist = "Jeff Easley"
        flavorText = "\"Honor your steed and it will carry you to great deeds—and bring you home to tell of them.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/6/368322d7-d399-45e1-8d7f-8001d048071e.jpg"
    }
}

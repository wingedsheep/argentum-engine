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
 * Stromgald Crusader
 * {B}{B}
 * Creature — Zombie Knight
 * 2/1
 *
 * Protection from white
 * {B}: This creature gains flying until end of turn.
 * {B}{B}: This creature gets +1/+0 until end of turn.
 */
val StromgaldCrusader = card("Stromgald Crusader") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Knight"
    oracleText = "Protection from white\n" +
        "{B}: This creature gains flying until end of turn.\n" +
        "{B}{B}: This creature gets +1/+0 until end of turn."
    power = 2
    toughness = 1

    keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.WHITE)))

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{B}{B}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "71"
        artist = "Volkan Baǵa"
        flavorText = "\"The White-Shielders think their code justifies their actions. In truth it only binds their hands.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a5baeff5-40e9-47b6-85a8-3a6548565b5f.jpg"
    }
}

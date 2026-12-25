package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Steam Spitter
 * {4}{G}
 * Creature — Spider
 * 1/5
 *
 * Reach (This creature can block creatures with flying.)
 * {R}: This creature gets +1/+0 until end of turn.
 */
val SteamSpitter = card("Steam Spitter") {
    manaCost = "{4}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Spider"
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "{R}: This creature gets +1/+0 until end of turn."
    power = 1
    toughness = 5

    keywords(Keyword.REACH)

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "124"
        artist = "Christopher Rush"
        flavorText = "Its belly produces a boiling-hot fluid it can spit as a weapon or spin slowly enough to freeze into a defensive web."
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8aa585b7-cf7e-4f04-9490-1e6c53631647.jpg"
    }
}

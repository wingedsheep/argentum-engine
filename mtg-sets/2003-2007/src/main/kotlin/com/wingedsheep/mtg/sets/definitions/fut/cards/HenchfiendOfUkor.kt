package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Henchfiend of Ukor
 * {3}{R}
 * Creature — Ogre
 * 3/2
 * Haste
 * Echo {1}{B}
 * {B/R}: This creature gets +1/+0 until end of turn.
 *
 * The echo cost is black on a red card, so the color identity is B/R (as Scryfall lists it).
 */
val HenchfiendOfUkor = card("Henchfiend of Ukor") {
    manaCost = "{3}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Ogre"
    power = 3
    toughness = 2
    oracleText = "Haste\n" +
        "Echo {1}{B} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "{B/R}: This creature gets +1/+0 until end of turn."

    keywords(Keyword.HASTE)
    echo(ManaCost.parse("{1}{B}"))

    activatedAbility {
        cost = Costs.Mana("{B/R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "117"
        artist = "Nils Hamm"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b41cef7-bb16-4d89-9900-dc6d1f5200f0.jpg?1783943101"
    }
}

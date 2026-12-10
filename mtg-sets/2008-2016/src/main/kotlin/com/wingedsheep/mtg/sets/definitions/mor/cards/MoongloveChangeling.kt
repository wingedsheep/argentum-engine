package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Moonglove Changeling — Morningtide #67
 * {2}{B} · Creature — Shapeshifter · 2/2
 *
 * Changeling (This card is every creature type.)
 * {B}: This creature gains deathtouch until end of turn.
 */
val MoongloveChangeling = card("Moonglove Changeling") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Shapeshifter"
    power = 2
    toughness = 2
    oracleText = "Changeling (This card is every creature type.)\n" +
        "{B}: This creature gains deathtouch until end of turn. (Any amount of damage it deals to a " +
        "creature is enough to destroy that creature.)"

    keywords(Keyword.CHANGELING)

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.GrantKeyword(Keyword.DEATHTOUCH, EffectTarget.Self)
        description = "{B}: This creature gains deathtouch until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "67"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/6955348b-70e9-49c3-9343-9becf977abe8.jpg?1783942792"
    }
}

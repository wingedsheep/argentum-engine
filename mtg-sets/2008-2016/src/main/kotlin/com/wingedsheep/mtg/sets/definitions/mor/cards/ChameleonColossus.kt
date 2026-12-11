package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Chameleon Colossus — Morningtide #116 (canonical printing)
 * {2}{G}{G} · Creature — Shapeshifter · 4/4
 *
 * Changeling (This card is every creature type.)
 * Protection from black
 * {2}{G}{G}: This creature gets +X/+X until end of turn, where X is its power.
 *
 * The pump mirrors [com.wingedsheep.mtg.sets.definitions.avr.cards.YewSpirit]: X is read once as
 * the ability resolves, and negative power counts as 0.
 */
val ChameleonColossus = card("Chameleon Colossus") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Shapeshifter"
    power = 4
    toughness = 4
    oracleText = "Changeling (This card is every creature type.)\nProtection from black\n" +
        "{2}{G}{G}: This creature gets +X/+X until end of turn, where X is its power."

    keywords(Keyword.CHANGELING)
    keywordAbility(KeywordAbility.protectionFrom(Color.BLACK))

    activatedAbility {
        cost = Costs.Mana("{2}{G}{G}")
        val x = DynamicAmounts.nonNegative(DynamicAmounts.sourcePower())
        effect = Effects.ModifyStats(x, x, EffectTarget.Self)
        description = "{2}{G}{G}: This creature gets +X/+X until end of turn, where X is its power."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "116"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/5459f1e6-7019-427d-9e2d-e494b3cd52d2.jpg?1783942781"
    }
}

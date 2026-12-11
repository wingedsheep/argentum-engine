package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Doubling Cube
 * {2}
 * Artifact
 * {3}, {T}: Double the amount of each type of unspent mana you have.
 *
 * A mana ability (ruling) that, per type of mana (CR 106.1b: each colour, and colorless on its
 * own), adds as much again as the pool holds once the {3} is paid. Each type reads only its own
 * count, so adding one type never inflates the next. Restricted mana is counted but the added
 * mana is unrestricted (ruling: "Any restrictions on the unspent mana aren't copied").
 */
val DoublingCube = card("Doubling Cube") {
    manaCost = "{2}"
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Double the amount of each type of unspent mana you have."
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Effects.AddMana(Color.WHITE, DynamicAmounts.unspentMana(Player.You, ManaType.WHITE)) then
            Effects.AddMana(Color.BLUE, DynamicAmounts.unspentMana(Player.You, ManaType.BLUE)) then
            Effects.AddMana(Color.BLACK, DynamicAmounts.unspentMana(Player.You, ManaType.BLACK)) then
            Effects.AddMana(Color.RED, DynamicAmounts.unspentMana(Player.You, ManaType.RED)) then
            Effects.AddMana(Color.GREEN, DynamicAmounts.unspentMana(Player.You, ManaType.GREEN)) then
            Effects.AddColorlessMana(DynamicAmounts.unspentMana(Player.You, ManaType.COLORLESS))
        manaAbility = true
        timing = TimingRule.ManaAbility
    }
    metadata {
        rarity = Rarity.RARE
        collectorNumber = "116"
        artist = "Mark Tedin"
        flavorText = "The cube's surface is pockmarked with jagged runes that seem to shift when unobserved."
        imageUri = "https://cards.scryfall.io/normal/front/2/2/220d3a38-10f8-4d4a-84b8-f17b10a2cd6c.jpg"
    }
}

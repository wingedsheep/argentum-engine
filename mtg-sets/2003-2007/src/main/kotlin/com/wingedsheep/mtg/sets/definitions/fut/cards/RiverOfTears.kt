package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * River of Tears — Future Sight #179
 * Land
 *
 * {T}: Add {U}. If you played a land this turn, add {B} instead.
 *
 * The Raucous Audience shape: one mana ability whose colour is an [Effects.If] over
 * [Conditions.YouPlayedLandThisTurn], decided when the ability resolves (immediately — it's a mana
 * ability). The condition reads the land-play special action only, so a land put onto the battlefield
 * by an effect (Evolving Wilds) doesn't turn it black, per the ruling.
 */
val RiverOfTears = card("River of Tears") {
    manaCost = ""
    colorIdentity = "UB"
    typeLine = "Land"
    oracleText = "{T}: Add {U}. If you played a land this turn, add {B} instead."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.If(
            condition = Conditions.YouPlayedLandThisTurn(),
            then = Effects.AddMana(Color.BLACK),
            otherwise = Effects.AddMana(Color.BLUE),
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "179"
        artist = "Chris J. Anderson"
        flavorText = "\"The Westfolk wept, and their tears wore winding rivers into the cheek of the world.\"\n—Glem the Lonebard, \"Origins of Kholon\""
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d5b2058-99fc-4d9b-9e3d-056fa3fd1244.jpg?1783943087"
        ruling("2017-11-17", "The turn you play River of Tears, it will produce {B} when tapped for mana.")
        ruling("2017-11-17", "River of Tears produces {B} only after you've played a land, not after you've put a land onto the battlefield (such as with Evolving Wilds).")
    }
}

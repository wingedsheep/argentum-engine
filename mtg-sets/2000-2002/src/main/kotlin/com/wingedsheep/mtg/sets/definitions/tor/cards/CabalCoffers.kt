package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player


/**
 * Cabal Coffers
 * Land
 * {2}, {T}: Add {B} for each Swamp you control.
 */
val CabalCoffers = card("Cabal Coffers") {
    manaCost = ""
    colorIdentity = "B"
    typeLine = "Land"
    oracleText = "{2}, {T}: Add {B} for each Swamp you control."
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.AddMana(
            Color.BLACK,
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype(Subtype.SWAMP)).count()
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "139"
        artist = "Don Hazeltine"
        flavorText = "Deep within the Cabal's vault, the Mirari pulsed like a dead sun—and its darkness radiated across Otaria."
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2b934c78-258e-4b1e-9783-ec9f734e8776.jpg"
    }
}

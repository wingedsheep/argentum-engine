package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player

val LanternOfRevealing = card("Lantern of Revealing") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Add one mana of any color.\n" +
        "{4}, {T}: Look at the top card of your library. If it's a land card, you may put it onto the " +
        "battlefield tapped. If you don't put the card onto the battlefield, you may put it on the bottom " +
        "of your library."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        effect = Effects.Pipeline {
            val (land, rest) = chooseUpToSplit(1, gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1), Player.You)), filter = GameObjectFilter.Land)
            move(land, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped))
            toLibraryBottom(chooseUpTo(1, rest))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "318"
        artist = "Eytan Zana"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f43d21a-4400-4770-95a9-ce074ee68232.jpg?1783922674"
    }
}

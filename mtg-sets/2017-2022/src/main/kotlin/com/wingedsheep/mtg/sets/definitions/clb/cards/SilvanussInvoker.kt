package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SilvanussInvoker = card("Silvanus's Invoker") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dragon Druid"
    power = 3
    toughness = 2
    oracleText = "Conjure Elemental — {8}: Untap target land you control. It becomes an 8/8 Elemental creature with " +
        "trample and haste until end of turn. It's still a land."

    activatedAbility {
        cost = Costs.Mana("{8}")
        val t = target(TargetFilter.LandYouControl)
        effect = Effects.Untap(t) then Effects.BecomeCreature(t, 8, 8, keywords = setOf(Keyword.TRAMPLE, Keyword.HASTE), creatureTypes = setOf("Elemental"))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "254"
        artist = "Leanna Crossan"
        flavorText = "\"Arise, friend, and seize the horizon in the name of the Oak Father.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f1dd1bb8-013b-4028-becd-e0cb4b84f1ad.jpg?1783922702"
    }
}

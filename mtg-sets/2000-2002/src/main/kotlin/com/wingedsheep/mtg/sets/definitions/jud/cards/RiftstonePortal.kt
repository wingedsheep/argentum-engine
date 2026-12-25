package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.values.ManaColorSet

val RiftstonePortal = card("Riftstone Portal") {
    colorIdentity = "WG"
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "As long as this card is in your graveyard, lands you control have \"{T}: Add {G} or {W}.\""

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    staticAbility {
        activeZones = setOf(Zone.GRAVEYARD)
        val mana = grantedActivatedAbility {
            cost = Costs.Tap
            effect = Effects.AddManaOfChoice(ManaColorSet.Specific(setOf(Color.GREEN, Color.WHITE)))
            manaAbility = true
            timing = TimingRule.ManaAbility
        }
        ability = GrantStaticAbility(
            ability = GrantActivatedAbility(mana, GroupFilter.source()),
            filter = GroupFilter(GameObjectFilter.Land.youControl()),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "143"
        artist = "Don Hazeltine"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/92ece630-e484-4221-911f-e32048894f23.jpg"
    }
}

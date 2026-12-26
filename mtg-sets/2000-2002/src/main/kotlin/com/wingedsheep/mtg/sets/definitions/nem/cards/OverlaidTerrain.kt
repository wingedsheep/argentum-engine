package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val OverlaidTerrain = card("Overlaid Terrain") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, sacrifice all lands you control.\n" +
        "Lands you control have \"{T}: Add two mana of any one color.\""

    replacementEffect(OnEnterRun(Effects.SacrificeAll(GameObjectFilter.Land.youControl())))

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                effect = Effects.AddAnyColorMana(2)
                manaAbility = true
                timing = TimingRule.ManaAbility
            },
            filter = GroupFilter(GameObjectFilter.Land.youControl())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "108"
        artist = "DiTerlizzi"
        flavorText = "One must reap before one can sow."
        imageUri = "https://cards.scryfall.io/normal/front/2/3/230c7926-9a4b-4ead-b4c8-889f84210545.jpg?1783945814"
        ruling("2004-10-04", "You sacrifice your lands right before this enchantment enters. There is no way to tap your lands using the 2-mana ability before they are sacrificed.")
    }
}

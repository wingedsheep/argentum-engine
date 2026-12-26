package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ShovingMatch = card("Shoving Match") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Until end of turn, all creatures gain \"{T}: Tap target creature.\""

    spell {
        effect = Effects.GrantActivatedAbilityToGroup(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                val creature = target(TargetFilter.Creature)
                effect = Effects.Tap(creature)
            },
            filter = GroupFilter.AllCreatures
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "103"
        artist = "Dave Dorman"
        flavorText = "Rishadan barkeeps know something the Mercadians have yet to learn: if you keep pushing, someone will eventually push back."
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa9f4787-9b29-4f57-b105-1f9eb4bb8861.jpg?1783945960"
    }
}

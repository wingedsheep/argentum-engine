package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BlindingPowder = card("Blinding Powder") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has \"Unattach Blinding Powder: Prevent all combat damage that would be dealt to this creature this turn.\"\n" +
        "Equip {2} ({2}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = GrantActivatedAbility(grantedActivatedAbility {
            cost = Costs.UnattachGrantingPermanent
            effect = Effects.PreventDamage(EffectTarget.Self, combatOnly = true)
        })
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "153"
        artist = "Greg Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f097fbb8-0db5-4ceb-8972-dcd21b3fb4d5.jpg?1783944179"
    }
}

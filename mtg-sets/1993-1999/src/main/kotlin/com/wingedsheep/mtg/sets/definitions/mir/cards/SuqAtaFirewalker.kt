package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeTargetedBy
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.UntargetableBy

val SuqAtaFirewalker = card("Suq'Ata Firewalker") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 0
    toughness = 1
    oracleText = "This creature can't be the target of red spells or abilities from red sources.\n" +
        "{T}: This creature deals 1 damage to any target."

    staticAbility {
        ability = CantBeTargetedBy(UntargetableBy.SourcesOfColor(ProtectionScope.Color(Color.RED)))
    }

    activatedAbility {
        cost = Costs.Tap
        val recipient = target(Targets.Any)
        effect = Effects.DealDamage(1, recipient)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "David O'Connor"
        flavorText = "\"Comfortable even in a furnace? I've never met one who'd accept my wager.\"\n—Talibah, embermage"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8a7c22e-fe96-4960-96d4-ee85abec3281.jpg?1783947101"
    }
}

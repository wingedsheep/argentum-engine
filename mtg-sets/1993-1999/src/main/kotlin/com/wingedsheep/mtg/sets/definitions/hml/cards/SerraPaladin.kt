package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SerraPaladin = card("Serra Paladin") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    power = 2
    toughness = 2
    oracleText = "{T}: Prevent the next 1 damage that would be dealt to any target this turn.\n" +
        "{1}{W}{W}, {T}: Target creature gains vigilance until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val recipient = target(Targets.Any)
        effect = Effects.PreventNextDamage(1, recipient)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}{W}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.VIGILANCE, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "17"
        artist = "Pete Venters"
        flavorText = "\"Would that I could be a Paladin again, but the dead hold no place among their ranks.\"\n—Ihsan's Shade"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7bd25adf-4d97-4229-abdb-1c060036cfbd.jpg?1783947301"
    }
}

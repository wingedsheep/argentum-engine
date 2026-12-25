package com.wingedsheep.mtg.sets.definitions.yotj.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RubyCollector = card("Ruby Collector") {
    manaCost = "{W}"
    colorIdentity = "WR"
    typeLine = "Creature — Human Detective"
    power = 1
    toughness = 1
    oracleText = "When you attack with three or more creatures, conjure a card named Mox Ruby into your hand. This " +
        "ability triggers only once.\n" +
        "{1}{R}: Creatures you control get +1/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.you.attacks(minAttackers = 3)
        triggersOnce = true
        effect = Effects.Conjure("Mox Ruby")
    }

    activatedAbility {
        cost = Costs.Mana("{1}{R}")
        effect = Patterns.Group.modifyStatsForAll(1, 0, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Cristi Balanescu"
        flavorText = "\"Justice outruns the defiant.\"\n—Amulet inscription"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/186ae115-4bf0-4121-afe6-8ba7a38c7466.jpg?1793878017"
    }
}

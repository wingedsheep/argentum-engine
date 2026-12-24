package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SwordOfTheChosen = card("Sword of the Chosen") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Legendary Artifact"
    oracleText = "{T}: Target legendary creature gets +2/+2 until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature.legendary())
        effect = Effects.ModifyStats(2, 2, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "141"
        artist = "Adam Rex"
        flavorText = "One shard of Selenia yet remained."
        imageUri = "https://cards.scryfall.io/normal/front/4/0/401678d7-11dc-47ec-be28-4facdd949bc1.jpg?1783946536"
    }
}

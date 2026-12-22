package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.AnyTarget

val Remedy = card("Remedy") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Prevent the next 5 damage that would be dealt this turn to any number of targets, divided as you " +
        "choose."

    spell {
        target = AnyTarget(count = 5, minCount = 0, optional = true)
        effect = Effects.PreventDamage(amount = DynamicAmounts.fixed(5), dividedAmongTargets = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "17"
        artist = "Zina Saunders"
        flavorText = "\"These things will protect you while I'm gone, remind you of my love for you.\"\n—\"Love Song of Night and Day\""
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2a0b7162-4422-4dfb-a6ca-8d89fa74e6dc.jpg?1783947005"
        ruling("2022-12-08", "You divide the prevention effects as you cast Remedy, not as it resolves. Each target must be assigned at least 1 prevention “shield.” You can’t choose more than five targets and assign none to a target.")
        ruling("2022-12-08", "If some of the targets become illegal, the original division of prevention effects still applies, but the effects that would have been created for illegal targets aren’t created at all.")
        ruling("2022-12-08", "If multiple sources would deal damage to an affected target at once, that target or that target’s controller chooses which source’s damage to prevent for each “shield.”")
        ruling("2022-12-08", "If multiple replacement effects apply to a player or permanent being dealt damage, that player or the controller of that permanent chooses the order to apply them, not the controller of the source of damage.")
    }
}

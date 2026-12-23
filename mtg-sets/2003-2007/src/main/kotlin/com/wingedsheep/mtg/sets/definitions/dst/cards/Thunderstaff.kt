package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Thunderstaff = card("Thunderstaff") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "As long as this artifact is untapped, if a creature would deal combat damage to you, prevent 1 of " +
        "that damage.\n" +
        "{2}, {T}: Attacking creatures get +1/+0 until end of turn."

    replacementEffect(
        PreventDamage(
            amount = DynamicAmounts.fixed(1),
            restrictions = listOf(Conditions.SourceIsUntapped),
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.You,
                source = GameObjectFilter.Creature,
                damageType = DamageType.Combat
            )
        )
    )

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Patterns.Group.modifyStatsForAll(1, 0, GroupFilter(GameObjectFilter.Creature.attacking()))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "153"
        artist = "Kaja Foglio"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84d23ce7-3880-40e7-985b-a8dce97ff77c.jpg?1783944415"
        ruling("2004-12-01", "If Thunderstaff is untapped, it prevents 1 damage from each creature, each time it would deal combat damage to you. So if three creatures with double strike attack you and aren’t blocked, Thunderstaff will prevent a total of 6 damage.")
    }
}

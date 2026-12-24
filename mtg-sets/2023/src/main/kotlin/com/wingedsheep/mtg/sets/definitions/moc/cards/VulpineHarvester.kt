package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VulpineHarvester = card("Vulpine Harvester") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Phyrexian Fox"
    power = 3
    toughness = 3
    oracleText = "Whenever one or more Phyrexians you control attack, return target artifact card from your " +
        "graveyard to the battlefield if its mana value is less than or equal to their total power."

    triggeredAbility {
        trigger = Triggers.you.attacks(with = GameObjectFilter.Creature.withSubtype("Phyrexian"))
        val t = target(TargetFilter(GameObjectFilter.Artifact.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.If(
            Conditions.CompareAmounts(
                DynamicAmounts.manaValueOf(t), ComparisonOperator.LTE,
                DynamicAmounts.triggeringAttackersTotalPower()
            ),
            Effects.PutOntoBattlefieldFromGraveyard(t)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Brent Hollowell"
        flavorText = "\"Fear the fox given strength to match its cunning.\"\n—Vivien Reid"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42ebea93-14ba-4405-84a2-95e51a777ed5.jpg?1783917288"
        ruling("2023-04-14", "You may choose any artifact card in your graveyard as the target of Vulpine Harvester’s triggered ability. The total power of the attacking Phyrexians is checked as the ability resolves to determine if that card is returned to the battlefield or not. Use the power of each of those creatures at that time, even if the creature is no longer attacking or no longer a Phyrexian. If the creature isn’t on the battlefield, use its power from when it was last on the battlefield. If the artifact card’s mana value is greater than the total power, it stays in your graveyard.")
    }
}

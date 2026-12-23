package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val SpoilsOfWar = card("Spoils of War") {
    manaCost = "{X}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "X is the number of artifact and/or creature cards in an opponent's graveyard as you cast this " +
        "spell.\n" +
        "Distribute X +1/+1 counters among any number of target creatures."

    spell {
        xDefinedByOpponent = DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.CreatureOrArtifact)
        targets(
            TargetFilter.Creature,
            unlimited = true,
            dynamicMaxCount = DynamicAmounts.xValue()
        )
        effect = Effects.DistributeCountersAmongTargets(DynamicAmounts.xValue())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "164"
        artist = "Pete Venters"
        flavorText = "\"This is the fun part!\"\n—Ib Halfheart, Goblin Tactician"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b38af8bd-d927-46d0-a1b1-fb437ea9ea66.jpg?1783947494"
        ruling("2008-08-01", "X is set as you cast the spell to be exactly the number of appropriate cards in an opponent’s graveyard. You can’t choose a higher or lower value for X.")
    }
}

package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val ArcumsSleigh = card("Arcum's Sleigh") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}: Target creature gains vigilance until end of turn. Activate only during combat and only " +
        "if defending player controls a snow land."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.VIGILANCE, creature)
        restrictions = listOf(
            ActivationRestriction.DuringPhase(Phase.COMBAT),
            ActivationRestriction.OnlyIfCondition(Exists(Player.DefendingPlayer, Zone.BATTLEFIELD, GameObjectFilter.Land.snow()))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "309"
        artist = "Tom Wänerstrand"
        flavorText = "\"With the proper equipment and caution, one can travel anywhere.\"\n—Arcum Dagsson, Soldevi Machinist"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9780ce2-756c-48e5-9936-45f6a224f61d.jpg?1783947462"
    }
}

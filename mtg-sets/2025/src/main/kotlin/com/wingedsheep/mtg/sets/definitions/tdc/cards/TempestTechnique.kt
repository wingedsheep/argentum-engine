package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetObject

val TempestTechnique = card("Tempest Technique") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Storm (When you cast this spell, copy it for each spell cast before it this turn. You may choose " +
        "new targets for the copies. Copies become tokens.)\n" +
        "Enchant creature you control\n" +
        "Enchanted creature gets +1/+1 for each enchantment you control."

    keywords(Keyword.STORM)

    auraTarget = TargetObject(filter = TargetFilter.CreatureYouControl)

    staticAbility {
        val bonus = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Enchantment).count()
        ability = GrantDynamicStats(GroupFilter.attachedCreature(), bonus, bonus)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Nino Vecia"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d5ee7cc-4854-4b52-ba9b-64d5a401fca1.jpg?1783907183"
        ruling("2025-04-04", "Spells cast from zones other than a player’s hand and spells that were countered or otherwise failed to resolve are counted by the storm ability.")
        ruling("2025-04-04", "The copies are put directly onto the stack. They aren’t cast and won’t be counted by other spells with storm cast later in the turn.")
        ruling("2025-04-04", "A resolving copy of a permanent spell becomes a token. That token isn’t “created” and won’t interact with abilities that care about tokens being created.")
        ruling("2025-04-04", "A copy of a spell can be countered like any other spell, but it must be countered individually. Countering a spell with storm won’t affect the copies.")
        ruling("2025-04-04", "The triggered ability that creates the copies can itself be countered by anything that can counter a triggered ability. If it is countered, no copies will be put onto the stack.")
    }
}

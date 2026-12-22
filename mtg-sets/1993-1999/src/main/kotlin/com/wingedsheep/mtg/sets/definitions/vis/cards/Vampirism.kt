package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Vampirism = card("Vampirism") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When this Aura enters, draw a card at the beginning of the next turn's upkeep.\n" +
        "Enchanted creature gets +1/+1 for each other creature you control.\n" +
        "Other creatures you control get -1/-1."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    val others = GameObjectFilter.Creature.notAttachedToBySource()

    staticAbility {
        val count = DynamicAmounts.battlefield(Player.You, others).count()
        ability = GrantDynamicStats(GroupFilter.attachedCreature(), count, count)
    }

    staticAbility {
        ability = ModifyStats(-1, -1, GroupFilter(others.youControl()))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "73"
        artist = "Gary Leach"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2dff2817-1813-410f-aca7-96e8f9f4ce81.jpg?1783946990"
    }
}

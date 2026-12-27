package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MephiticOoze = card("Mephitic Ooze") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Ooze"
    power = 0
    toughness = 5
    oracleText = "This creature gets +1/+0 for each artifact you control.\n" +
        "Whenever this creature deals combat damage to a creature, destroy that creature. The creature " +
        "can't be regenerated."

    staticAbility {
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Artifact).count(),
            toughnessBonus = DynamicAmounts.fixed(0)
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyCreature)
        effect = Effects.Destroy(EffectTarget.TriggeringEntity, noRegenerate = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Alex Horley-Orlandelli"
        flavorText = "In Mephidross, refuse doesn't last long—it's all scavenged, reanimated, or consumed."
        imageUri = "https://cards.scryfall.io/normal/front/5/4/5465de95-1249-4f14-a2e3-2b2861dfe058.jpg?1783944442"
    }
}

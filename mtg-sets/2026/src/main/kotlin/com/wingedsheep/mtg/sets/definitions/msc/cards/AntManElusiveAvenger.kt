package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AntManElusiveAvenger = card("Ant-Man, Elusive Avenger") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Human Rogue Hero"
    power = 1
    toughness = 2
    oracleText = "Ant-Man can't be blocked by creatures with greater power.\n" +
        "Whenever Ant-Man deals combat damage to a player, create that many Treasure tokens."

    staticAbility {
        ability = CantBeBlockedBy(blockerFilter = GameObjectFilter.Creature.powerGreaterThanEntity(EffectTarget.Self))
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.CreateTreasure(DynamicAmounts.triggerDamageAmount())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Steve Morris"
        flavorText = "\"Break into vaults? Very 'old me.' Slip into vaults through subatomic gaps? Now we're talking.\"\n—Ant-Man, Scott Lang"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/18e2b0a4-0ed3-48e6-8334-198a19e54bff.jpg?1783903274"
    }
}

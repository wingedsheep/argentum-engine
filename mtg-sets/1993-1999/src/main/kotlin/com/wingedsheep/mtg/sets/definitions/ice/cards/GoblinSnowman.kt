package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GoblinSnowman = card("Goblin Snowman") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature blocks, prevent all combat damage that would be dealt to and dealt by it " +
        "this turn.\n" +
        "{T}: This creature deals 1 damage to target creature it's blocking."

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = Effects.PreventCombatDamageToAndBy()
    }

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter(GameObjectFilter.Creature.blockedBySource()))
        effect = Effects.DealDamage(1, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "191"
        artist = "Daniel Gelon"
        flavorText = "\"Strength in numbers? Right.\"\n—Ib Halfheart, Goblin Tactician"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5bbb260a-6763-4d1c-a009-4e34cd572519.jpg?1783947488"
    }
}

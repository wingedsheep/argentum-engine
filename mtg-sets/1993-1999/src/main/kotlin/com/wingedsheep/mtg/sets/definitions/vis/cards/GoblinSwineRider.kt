package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val GoblinSwineRider = card("Goblin Swine-Rider") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature becomes blocked, it deals 2 damage to each attacking creature and each " +
        "blocking creature."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Patterns.Group.dealDamageToAll(2, GroupFilter(GameObjectFilter.Creature.attackingOrBlocking()))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "81"
        artist = "Geofrey Darrow & I. Rabarot"
        flavorText = "\"May you get the mount you deserve.\"\n—Suq'Ata curse"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49980982-d534-4204-bc15-3e6c4ffa1a53.jpg?1783946989"
    }
}

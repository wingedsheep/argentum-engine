package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val VillagePillagers = card("Village Pillagers") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 5
    toughness = 5
    oracleText = "Wither (This deals damage to creatures in the form of -1/-1 counters.)\n" +
        "When this creature enters, it deals 1 damage to each creature your opponents control.\n" +
        "Whenever a creature an opponent controls with a counter on it dies, you create a tapped Treasure " +
        "token."

    keywords(Keyword.WITHER)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Group.dealDamageToAll(1, GroupFilter.AllCreaturesOpponentsControl)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.opponentControls().withAnyCounter()).dies()
        effect = Effects.CreateTreasure(tapped = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a1e34ec4-6a85-4e22-9be9-f27dda5752d6.jpg?1783904602"
        ruling("2025-11-17", "Wither applies to any damage dealt to creatures by Village Pillagers. This includes combat damage as well as anything that causes it to deal noncombat damage, such as the effect of its second ability.")
    }
}

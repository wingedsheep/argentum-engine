package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val GeordiLaForgeInnovator = card("Geordi La Forge, Innovator") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Artificer"
    power = 2
    toughness = 3
    oracleText = "Geordi La Forge can't be blocked if you control a Spacecraft.\n" +
        "Whenever Geordi La Forge deals combat damage to a player, draw a card."

    staticAbility {
        ability = GrantKeyword(AbilityFlag.CANT_BE_BLOCKED.name, GroupFilter.source())
        condition = Conditions.YouControl(GameObjectFilter.Permanent.withSubtype("Spacecraft"))
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Ryan Valle"
        flavorText = "\"There's theory, and there's application. They don't always jibe.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b45ddbca-b89d-4552-b870-839aa281e113.jpg?1792940969"
    }
}

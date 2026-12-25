package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.events.Recipient

val TheIndomitable = card("The Indomitable") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Artifact — Vehicle"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "Whenever a creature you control deals combat damage to a player, draw a card.\n" +
        "Crew 3\n" +
        "You may cast this card from your graveyard as long as you control three or more tapped Pirates " +
        "and/or Vehicles."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.DrawCards(1)
    }

    keywordAbility(KeywordAbility.crew(3))

    staticAbility {
        ability = MayCastSelfFromZones(
            zones = listOf(Zone.GRAVEYARD),
            condition = Conditions.YouControlAtLeast(
                3, GameObjectFilter.Any.withSubtype("Pirate").tapped() or GameObjectFilter.Any.withSubtype("Vehicle").tapped()
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Samuel Perin"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/736cabaf-1387-4035-8751-3976eb835c8a.jpg?1783913923"
        ruling("2023-11-10", "The Indomitable checks if you control three or more tapped Pirates and/or Vehicles only as you begin to cast it. Once you begin to cast The Indomitable from your graveyard, it doesn't matter what happens to the tapped Pirates and/or Vehicles you control.")
        ruling("2023-11-10", "If The Indomitable is countered or dies after being cast from your graveyard, it returns to the graveyard. It may be cast this way again later.")
        ruling("2023-11-10", "You still pay The Indomitable's costs when casting it from your graveyard.")
        ruling("2023-11-10", "The casting permission granted by The Indomitable's last ability doesn't change when you may cast it from your graveyard.")
        ruling("2023-11-10", "Only tapped Pirates and tapped Vehicles count toward the casting permission from The Indomitable's last ability.")
        ruling("2023-11-10", "Once you begin casting a spell from your graveyard, it immediately moves to the stack. Players can't take any actions until you've finished casting the spell.")
    }
}

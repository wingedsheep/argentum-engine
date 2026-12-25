package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.references.Player

val DragonManReformedRobot = card("Dragon Man, Reformed Robot") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Artifact Creature — Dragon Robot"
    toughness = 5
    oracleText = "Flying\n" +
        "Dragon Man's power is equal to the greatest mana value among noncreature permanents you control " +
        "and noncreature cards in your graveyard.\n" +
        "You may cast this card from your graveyard by discarding a card in addition to paying its other " +
        "costs."

    keywords(Keyword.FLYING)

    dynamicPower(DynamicAmounts.max(
        DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.notCreature()).maxManaValue(),
        DynamicAmounts.zone(Player.You, Zone.GRAVEYARD, GameObjectFilter.Noncreature).maxManaValue()
    ))

    staticAbility {
        ability = MayCastSelfFromZones(
            zones = listOf(Zone.GRAVEYARD),
            additionalCost = Costs.additional.DiscardCards(1)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "82"
        artist = "Gintas Galvanauskas"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/527e930b-b233-432c-a0dc-73c68ea3f686.jpg?1783903271"
    }
}

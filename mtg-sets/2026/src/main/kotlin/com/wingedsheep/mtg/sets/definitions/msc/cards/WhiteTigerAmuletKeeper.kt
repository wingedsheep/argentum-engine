package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val WhiteTigerAmuletKeeper = card("White Tiger, Amulet Keeper") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Hero"
    power = 3
    toughness = 1
    oracleText = "{3}{G}, Exile this card from your graveyard: Draw a card. You may put a land card from your hand " +
        "onto the battlefield."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{G}"), Costs.ExileSelf)
        effect = Effects.DrawCards(1) then
            Effects.May(Patterns.Hand.putFromHand(GameObjectFilter.Land, count = 1))
        activateFromZone = Zone.GRAVEYARD
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "736"
        artist = "Taurin Clarke"
        flavorText = "\"Now is the hour of light! This is the time . . . of the White Tiger!\""
        imageUri = "https://cards.scryfall.io/normal/front/b/a/babf0f59-0199-4dba-a149-f62261115f5e.jpg?1783903033"
    }
}

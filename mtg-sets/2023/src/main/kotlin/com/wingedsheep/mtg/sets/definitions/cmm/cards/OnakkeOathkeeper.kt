package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AttackTax
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val OnakkeOathkeeper = card("Onakke Oathkeeper") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Ogre Spirit"
    power = 0
    toughness = 4
    oracleText = "Creatures can't attack planeswalkers you control unless their controller pays {1} for each " +
        "creature they control that's attacking a planeswalker you control.\n" +
        "{4}{W}{W}, Exile this card from your graveyard: Return target planeswalker card from your " +
        "graveyard to the battlefield."

    staticAbility {
        ability = AttackTax(amountPerAttacker = DynamicAmounts.fixed(1), coversPlaneswalkers = true, coversPlayer = false)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}{W}{W}"), Costs.ExileSelf)
        val t = target(TargetFilter(GameObjectFilter.Planeswalker.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
        activateFromZone = Zone.GRAVEYARD
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "722"
        artist = "Arash Radkia"
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55d0caac-50c0-434e-af77-9ebd2a466415.jpg?1783915485"
        ruling("2023-07-28", "In a Two-Headed Giant game, creatures can attack planeswalkers your teammate controls without requiring a mana payment.")
    }
}

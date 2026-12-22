package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Betrayal = card("Betrayal") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature an opponent controls\n" +
        "Whenever enchanted creature becomes tapped, you draw a card."

    auraTarget = TargetObject(filter = TargetFilter.CreatureOpponentControls)

    triggeredAbility {
        trigger = Triggers.attached.becomesTapped()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "26"
        artist = "Gary Leach"
        flavorText = "\"Sometimes a burden can be borne only on the shoulders of a willing enemy.\"\n—Suq'Ata aphorism"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f9b5c75-882e-4fe4-827f-584080e91485.jpg?1783947002"
        ruling("2004-10-04", "If it ever enchants a creature that isn’t controlled by an opponent of Betrayal’s controller, then it’s put into the graveyard as a State-Based Action.")
    }
}

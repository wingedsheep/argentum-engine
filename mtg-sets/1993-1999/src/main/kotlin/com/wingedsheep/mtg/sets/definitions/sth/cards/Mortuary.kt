package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Mortuary = card("Mortuary") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature is put into your graveyard from the battlefield, put that card on top of your " +
        "library."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.ownedByYou()).dies()
        effect = Effects.PutOnTopOfLibrary(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Robert Bliss"
        flavorText = "\"Think of them not as failures but as works in progress.\"\n—Volrath"
        imageUri = "https://cards.scryfall.io/normal/front/8/6/860f46ea-6fd0-456d-971d-8d1eccc7fa60.jpg?1783946561"
        ruling("2004-10-04", "This is not an optional ability.")
    }
}

package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Sanctimony = card("Sanctimony") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent taps a Mountain for mana, you may gain 1 life."

    triggeredAbility {
        trigger = Triggers.anOpponent.tapsLandForMana(GameObjectFilter.Land.withSubtype(Subtype.MOUNTAIN))
        effect = Effects.May(Effects.GainLife(1))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "Mark Brill"
        flavorText = "\"To forgive our enemies is to forgive ourselves.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cfc6b744-92c7-4839-9b27-833bedb92bba.jpg?1783946083"
        ruling("2004-10-04", "Gaining life is optional. If you forget, you can’t go back later even if it is something you usually do.")
    }
}

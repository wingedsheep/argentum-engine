package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WhiptailMoloch = card("Whiptail Moloch") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard"
    power = 6
    toughness = 3
    oracleText = "When this creature enters, it deals 3 damage to target creature you control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.DealDamage(3, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "79"
        artist = "Darrell Riche"
        flavorText = "\"It wags its tail when it's happy. It wags its tail when it's angry. Nope, there's no good time to be around a whiptail.\"\n—Rugar, Leaguehall Infirmary patient"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/ccd8e674-49be-47b7-910d-736c9acfa916.jpg?1783943414"
    }
}

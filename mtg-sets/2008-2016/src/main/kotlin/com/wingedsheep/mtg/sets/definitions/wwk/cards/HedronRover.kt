package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Hedron Rover
 * {4}
 * Artifact Creature — Construct
 * 2/2
 * Landfall — Whenever a land you control enters, this creature gets +2/+2 until end of turn.
 */
val HedronRover = card("Hedron Rover") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 2
    toughness = 2
    oracleText = "Landfall — Whenever a land you control enters, this creature gets +2/+2 until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "125"
        artist = "Jason Felix"
        flavorText = "\"Now that it has woken up and wandered off, we should go see what it was guarding.\"\n" +
            "—Gotzen, Bulwark explorer"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0a36448-ca96-4c10-baf9-89c248c3510b.jpg"
    }
}

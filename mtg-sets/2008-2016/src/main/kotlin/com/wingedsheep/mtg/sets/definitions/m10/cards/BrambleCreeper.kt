package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Bramble Creeper
 * {4}{G}
 * Creature — Elemental
 * 0/3
 * Whenever this creature attacks, it gets +5/+0 until end of turn.
 */
val BrambleCreeper = card("Bramble Creeper") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental"
    power = 0
    toughness = 3
    oracleText = "Whenever this creature attacks, it gets +5/+0 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(5, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "171"
        artist = "Carl Critchlow"
        flavorText = "\"I've seen the fully grown ones tear a baloth to gory ribbons in seconds.\"\n" +
            "—Kivi, thornberry harvester"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74148e2e-ac21-414a-9b6c-410988d7fdd0.jpg"
    }
}

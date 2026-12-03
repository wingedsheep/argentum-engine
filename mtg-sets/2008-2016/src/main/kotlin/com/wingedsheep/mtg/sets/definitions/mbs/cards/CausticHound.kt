package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Caustic Hound — Mirrodin Besieged #40
 * {5}{B} · Creature — Phyrexian Dog · 4/4
 *
 * When this creature dies, each player loses 4 life.
 *
 * "Each player" includes the Hound's controller — [Player.Each], as on Deathcurse Ogre.
 */
val CausticHound = card("Caustic Hound") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Dog"
    power = 4
    toughness = 4
    oracleText = "When this creature dies, each player loses 4 life."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.LoseLife(4, EffectTarget.PlayerRef(Player.Each))
        description = "When this creature dies, each player loses 4 life."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "40"
        artist = "Dave Allsop"
        flavorText = "At first, the Mirrans aimed for its exposed gut. The survivors quickly learned to do otherwise."
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2a54115f-150a-4ae2-a5c7-20e2ba884dd1.jpg?1783941385"
    }
}

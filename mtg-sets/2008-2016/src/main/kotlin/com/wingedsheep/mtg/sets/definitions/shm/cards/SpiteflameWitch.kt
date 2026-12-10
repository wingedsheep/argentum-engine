package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Spiteflame Witch — Shadowmoor #197
 * {1}{B/R} · Creature — Elemental Shaman · 2/1
 *
 * {B}{R}: Each player loses 1 life.
 *
 * "Each player" includes the Witch's controller — [Player.Each], as on Deathcurse Ogre.
 */
val SpiteflameWitch = card("Spiteflame Witch") {
    manaCost = "{1}{B/R}"
    colorIdentity = "BR"
    typeLine = "Creature — Elemental Shaman"
    power = 2
    toughness = 1
    oracleText = "{B}{R}: Each player loses 1 life."

    activatedAbility {
        cost = Costs.Mana("{B}{R}")
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.Each))
        description = "{B}{R}: Each player loses 1 life."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "197"
        artist = "William O'Connor"
        flavorText = "Cinder beliefs revolve around the Path of Sorrow, a spiritual descent into oblivion. They don't mind taking others on their journey down."
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41d1a332-f950-4f56-9b1e-37c0954e72f6.jpg?1783942724"
    }
}

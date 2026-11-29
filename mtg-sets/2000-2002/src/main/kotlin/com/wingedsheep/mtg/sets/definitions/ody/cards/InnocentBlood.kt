package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Innocent Blood — Odyssey #145 (earliest printing)
 * {B} · Sorcery
 *
 * Each player sacrifices a creature of their choice.
 */
val InnocentBlood = card("Innocent Blood") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each player sacrifices a creature of their choice."

    spell {
        effect = Effects.Sacrifice(
            GameObjectFilter.Creature,
            count = 1,
            target = EffectTarget.PlayerRef(Player.Each)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "145"
        artist = "Carl Critchlow"
        flavorText = "Zombies mourn for the living and celebrate those who will soon be given the gift of death."
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d26af8f6-df64-4027-880c-f2fae2d8103f.jpg?1783945243"
        ruling(
            "2016-06-08",
            "You can cast Innocent Blood even if some (or all) players control no creatures. " +
                "Those players are simply unaffected."
        )
    }
}

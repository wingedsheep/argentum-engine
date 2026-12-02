package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Geth's Verdict — New Phyrexia #61
 * {B}{B} · Instant
 */
val GethsVerdict = card("Geth's Verdict") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Target player sacrifices a creature of their choice and loses 1 life."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Sacrifice(GameObjectFilter.Creature, 1, player) then
            Effects.LoseLife(1, player)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "61"
        artist = "Whit Brachna"
        flavorText = "\"Everyone should owe you something.\"\n—Geth, Lord of the Vault"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a20b5a2-8613-49ed-b5cc-7cae9d0e0850.jpg?1783941314"
        ruling("2011-06-01", "As long as the player is a legal target when Geth's Verdict resolves, that player loses 1 life even if they didn't sacrifice a creature (most likely because they didn't control any).")
    }
}

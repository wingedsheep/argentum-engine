package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.dsl.Targets


/**
 * Chainer's Edict
 * {1}{B}
 * Sorcery
 * Target player sacrifices a creature of their choice.
 * Flashback {5}{B}{B} (You may cast this card from your graveyard for its flashback cost. Then exile it.)
 */
val ChainersEdict = card("Chainer's Edict") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player sacrifices a creature of their choice.\nFlashback {5}{B}{B} (You may cast this card from your graveyard for its flashback cost. Then exile it.)"
    spell {
        val t = target(Targets.Player)
        effect = Effects.Sacrifice(GameObjectFilter.Creature, 1, t)
    }
    keywordAbility(KeywordAbility.flashback("{5}{B}{B}"))
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "57"
        artist = "Ben Thompson"
        flavorText = "The pits have their own form of mercy."
        imageUri = "https://cards.scryfall.io/normal/front/0/1/014af391-3b4a-4aab-a3e9-f60e61016985.jpg"
    }
}

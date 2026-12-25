package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.madness
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Basking Rootwalla — Torment #121
 * {G} · Creature — Lizard · 1/1
 *
 * {1}{G}: This creature gets +2/+2 until end of turn. Activate only once each turn.
 * Madness {0}
 */
val BaskingRootwalla = card("Basking Rootwalla") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Lizard"
    power = 1
    toughness = 1
    oracleText = "{1}{G}: This creature gets +2/+2 until end of turn. Activate only once each turn.\n" +
        "Madness {0} (If you discard this card, discard it into exile. When you do, cast it for " +
        "its madness cost or put it into your graveyard.)"

    activatedAbility {
        cost = Costs.Mana("{1}{G}")
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OncePerTurn)
    }

    madness("{0}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "121"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a67768a-6cd9-4163-b941-752f29c87a8d.jpg?1783945144"
        ruling("2006-02-01", "If this card's ability is activated by one player, then another player takes control of it on the same turn, the second player can't activate its ability that turn.")
    }
}

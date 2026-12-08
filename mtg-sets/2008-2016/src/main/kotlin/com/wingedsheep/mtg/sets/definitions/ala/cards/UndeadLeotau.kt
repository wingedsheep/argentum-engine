package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Undead Leotau
 * {5}{B}
 * Creature — Zombie Cat
 * 3/4
 * {R}: This creature gets +1/-1 until end of turn.
 * Unearth {2}{B}
 */
val UndeadLeotau = card("Undead Leotau") {
    manaCost = "{5}{B}"
    colorIdentity = "BR"
    typeLine = "Creature — Zombie Cat"
    power = 3
    toughness = 4
    oracleText = "{R}: This creature gets +1/-1 until end of turn.\n" +
        "Unearth {2}{B} ({2}{B}: Return this card from your graveyard to the battlefield. It gains haste. " +
        "Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, -1, EffectTarget.Self)
    }

    unearth("{2}{B}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "90"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7ab9a62a-5503-430d-8b67-061a46b5c22c.jpg?1783942563"
    }
}

package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Hesitation = card("Hesitation") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "When a player casts a spell, sacrifice this enchantment and counter that spell."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        effect = Effects.SacrificeTarget(EffectTarget.Self) then Effects.CounterTriggeringSpell()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "33"
        artist = "Pete Venters"
        flavorText = "Gerrard hesitated, looking up at the enemy ship. The future hesitated with him, changed forever by the pause."
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e3ce5dbc-3597-42e8-859a-cac105c8102e.jpg?1783946568"
        ruling("2004-10-04", "Playing a land is not casting a spell, so playing a land will not trigger this card.")
    }
}

package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Benalish Veteran
 * {2}{W}
 * Creature — Human Soldier
 * 2 / 2
 *
 * Whenever this creature attacks, it gets +1/+1 until end of turn.
 */
val BenalishVeteran = card("Benalish Veteran") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    oracleText = "Whenever this creature attacks, it gets +1/+1 until end of turn."
    power = 2
    toughness = 2

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
        description = "Whenever this creature attacks, it gets +1/+1 until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "10"
        artist = "Steven Belledin"
        flavorText = "\"One day I will rest and join my comrades in the afterlife, but not while scum like you still sully this world.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/9/09a5603a-88c8-4b0c-b091-6d97e873859a.jpg"
    }
}

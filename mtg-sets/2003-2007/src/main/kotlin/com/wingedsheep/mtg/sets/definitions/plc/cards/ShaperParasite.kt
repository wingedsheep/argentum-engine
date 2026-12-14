package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Shaper Parasite
 * {1}{U}{U}
 * Creature — Illusion
 * 2/3
 * Morph {2}{U}
 * When this creature is turned face up, target creature gets +2/-2 or -2/+2 until end of turn.
 *
 * Only the target is chosen as the trigger goes on the stack; +2/-2 or -2/+2 is chosen as it
 * resolves ([Effects.ChooseAction]), so this isn't a modal ability.
 */
val ShaperParasite = card("Shaper Parasite") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 2
    toughness = 3
    oracleText = "Morph {2}{U} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)\n" +
        "When this creature is turned face up, target creature gets +2/-2 or -2/+2 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.turnedFaceUp()
        val creature = target(TargetFilter.Creature)
        effect = Effects.ChooseAction(listOf(
            EffectChoice(
                label = "Target creature gets +2/-2 until end of turn",
                effect = Effects.ModifyStats(2, -2, creature),
            ),
            EffectChoice(
                label = "Target creature gets -2/+2 until end of turn",
                effect = Effects.ModifyStats(-2, 2, creature),
            ),
        ))
        description = "When this creature is turned face up, target creature gets +2/-2 or -2/+2 until end of turn."
    }

    morph = "{2}{U}"

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "46"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d88afc02-522b-4c51-9509-aff54bbb41c8.jpg?1783943161"
        ruling("2007-02-01", "You choose whether the targeted creature gets +2/-2 or -2/+2 as the ability resolves.")
    }
}

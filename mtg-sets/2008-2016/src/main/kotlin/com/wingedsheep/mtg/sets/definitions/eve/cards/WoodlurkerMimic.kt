package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Woodlurker Mimic
 * {1}{B/G}
 * Creature — Shapeshifter
 * 2/1
 *
 * Whenever you cast a spell that's both black and green, this creature has base power and toughness 4/5 until end of turn and gains wither until end of turn. (It deals damage to creatures in the form of -1/-1 counters.)
 *
 * Same shape as [BattlegateMimic] (which carries the cycle's scenario test): base P/T 4/5 (layer 7b) and wither until end of turn.
 */
val WoodlurkerMimic = card("Woodlurker Mimic") {
    manaCost = "{1}{B/G}"
    typeLine = "Creature — Shapeshifter"
    power = 2
    toughness = 1
    oracleText = "Whenever you cast a spell that's both black and green, this creature has base power and toughness 4/5 until end of turn and gains wither until end of turn. (It deals damage to creatures in the form of -1/-1 counters.)"

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.BLACK).withColor(Color.GREEN))
        effect = Effects.SetBasePowerAndToughness(4, 5, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.WITHER, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "130"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d86dd5a9-4793-4ca2-b94d-4333781b1468.jpg?1783942665"
        ruling("2009-10-01", "The effect from the ability overwrites other effects that set power and/or toughness if and only if those effects existed before the ability resolved. It will not overwrite effects that modify power or toughness (whether from a static ability, counters, or a resolved spell or ability), nor will it overwrite effects that set power and toughness which come into existence after the ability resolves. Effects that switch the creature's power and toughness are always applied after any other power or toughness changing effects, including this one, regardless of the order in which they are created.")
        ruling("2008-08-01", "The ability triggers whenever you cast a spell that's both of its listed colors. It doesn't matter whether that spell also happens to be any other colors.")
        ruling("2008-08-01", "If you cast a spell that's the two appropriate colors for the second time in a turn, the ability triggers again. The Mimic will once again become the power and toughness stated in its ability, which could overwrite power- and toughness-setting effects that have been applied to it in the meantime.")
        ruling("2008-08-01", "Any other abilities the Mimic may have gained are not affected.")
    }
}

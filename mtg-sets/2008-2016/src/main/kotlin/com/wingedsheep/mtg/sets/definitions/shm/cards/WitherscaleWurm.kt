package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Witherscale Wurm
 * {4}{G}{G}
 * Creature — Wurm
 * 9/9
 * Whenever this creature blocks or becomes blocked by a creature, that creature gains wither until
 * end of turn.
 * Whenever this creature deals damage to an opponent, remove all -1/-1 counters from it.
 *
 * "By a creature" fires once per combat partner (the filtered `blocksOrBecomesBlocked` form), each
 * binding that partner as the triggering entity. The Wurm itself never gains wither. The second
 * trigger is any damage to an opponent, not just combat damage.
 */
val WitherscaleWurm = card("Witherscale Wurm") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm"
    power = 9
    toughness = 9
    oracleText = "Whenever this creature blocks or becomes blocked by a creature, that creature gains wither " +
        "until end of turn. (It deals damage to creatures in the form of -1/-1 counters.)\n" +
        "Whenever this creature deals damage to an opponent, remove all -1/-1 counters from it."

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(GameObjectFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.WITHER, EffectTarget.TriggeringEntity)
        description = "Whenever this creature blocks or becomes blocked by a creature, that creature " +
            "gains wither until end of turn."
    }

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.Opponent)
        effect = Effects.RemoveAllCountersOfType(CounterType.MINUS_ONE_MINUS_ONE, EffectTarget.Self)
        description = "Whenever this creature deals damage to an opponent, remove all -1/-1 counters from it."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "134"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/5187fc71-e4d3-4071-9ea1-d4513f30c529.jpg?1783942738"
        ruling("2008-05-01", "Witherscale Wurm's second ability triggers when it deals any damage to an opponent, not just combat damage.")
        ruling("2008-05-01", "Witherscale Wurm's first ability does *not* give Witherscale Wurm wither.")
    }
}

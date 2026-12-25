package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AdaptiveTrainingPost = card("Adaptive Training Post") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Artifact"
    oracleText = "Whenever you cast an instant or sorcery spell, if this artifact has fewer than three charge " +
        "counters on it, put a charge counter on it.\n" +
        "Remove three charge counters from this artifact: When you next cast an instant or sorcery spell " +
        "this turn, copy it and you may choose new targets for the copy."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        interveningIf = Conditions.SourceCounterCountAtMost(CounterType.CHARGE, 2)
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.CHARGE, 3)
        effect = Effects.CopyNextSpellCast(1, GameObjectFilter.InstantOrSorcery)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Ben Maier"
        imageUri = "https://cards.scryfall.io/normal/front/6/5/654a1564-0356-44ad-b1ab-8c1a556fc244.jpg?1783907183"
        ruling("2025-04-04", "You can’t choose to pay any additional costs for the copy. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copy too.")
        ruling("2025-04-04", "If the copied spell divides damage or distributes counters among a number of targets, the division and number of targets can’t be changed. If you choose new targets, you must choose the same number of targets.")
        ruling("2025-04-04", "If the spell has any targets, the copy will have the same targets unless you choose new ones. You may change any number of the targets, including all of them or none of them. The new targets must be legal.")
        ruling("2025-04-04", "The copy created by Adaptive Training Post’s last ability resolves before the spell it’s copying. It resolves even if the original spell is countered before the copy is created.")
        ruling("2025-04-04", "If the spell that’s copied has an X whose value was determined as it was cast, the copy will have the same value of X.")
        ruling("2025-04-04", "If the spell that’s copied is modal (that is, it says “Choose one —” or the like), the copy will have the same mode or modes. You can’t choose different ones.")
        ruling("2025-04-04", "The copy is created on the stack, so it’s not “cast.” Abilities that trigger when a player casts a spell won’t trigger.")
        ruling("2025-04-04", "After Adaptive Training Post’s last ability resolves, the next instant or sorcery spell you cast that turn will be copied whether or not it has targets.")
    }
}

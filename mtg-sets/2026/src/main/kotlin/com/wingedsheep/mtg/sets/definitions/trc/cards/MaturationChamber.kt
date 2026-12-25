package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MaturationChamber = card("Maturation Chamber") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Artifact"
    oracleText = "Whenever you cast an artifact spell, put a charge counter on this artifact.\n" +
        "{4}, {T}: Create a 1/1 colorless Borg artifact creature token for each charge counter on this " +
        "artifact. Activate only as a sorcery."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Artifact)
        effect = Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.countersOnSelf(CounterType.CHARGE),
            creatureTypes = setOf("Borg"),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/6/6/662d060a-719c-42bf-8bee-cf602a045ff0.jpg?1793364924"
        )
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Jonas De Ro"
        flavorText = "The Borg quest for perfection cannot be purely technological. Organic offspring are grown from the strongest traits available."
        imageUri = "https://cards.scryfall.io/normal/front/5/4/541f6458-1d63-49c7-91a5-b4b3dcf80da3.jpg?1793020870"
        ruling("2026-10-07", "Maturation Chamber's first ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered or otherwise leaves the stack without resolving.")
        ruling("2026-10-07", "If Maturation Chamber isn't on the battlefield as its last ability resolves, use the number of charge counters that were on it the last time it was on the battlefield to determine how many Borg creature tokens to create.")
    }
}

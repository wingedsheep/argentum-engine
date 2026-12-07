package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Lorthos, the Tidemaker — Zendikar #53 (canonical printing)
 * {5}{U}{U}{U} · Legendary Creature — Octopus · 8/8
 *
 * Whenever Lorthos attacks, you may pay {8}. If you do, tap up to eight target permanents. Those
 * permanents don't untap during their controllers' next untap steps.
 *
 * The up-to-eight targets are chosen as the trigger goes on the stack; the {8} is an optional
 * payment made as it resolves ([Effects.MayPay], affordability checked before the prompt — the
 * Numot, the Devastator shape). Each surviving target is tapped and gets DOESNT_UNTAP keyed to its
 * own controller's next untap step (the Frost Breath / Sudden Storm pair), so an already-tapped
 * target still skips that untap.
 */
val LorthosTheTidemaker = card("Lorthos, the Tidemaker") {
    manaCost = "{5}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Octopus"
    power = 8
    toughness = 8
    oracleText = "Whenever Lorthos attacks, you may pay {8}. If you do, tap up to eight target permanents. " +
        "Those permanents don't untap during their controllers' next untap steps."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        targets(TargetFilter.Permanent, count = 8, optional = true)
        effect = Effects.MayPay(
            cost = Effects.PayMana("{8}"),
            then = Effects.ForEachTarget(
                Effects.Tap(EffectTarget.ContextTarget(0)),
                Effects.GrantKeyword(
                    AbilityFlag.DOESNT_UNTAP,
                    EffectTarget.ContextTarget(0),
                    Duration.UntilAfterAffectedControllersNextUntap()
                )
            )
        )
        description = "Whenever Lorthos attacks, you may pay {8}. If you do, tap up to eight target permanents. " +
            "Those permanents don't untap during their controllers' next untap steps."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "53"
        artist = "Kekai Kotaki"
        flavorText = "When Lorthos emerges from his deepwater realm, the tides bow to his will and the coastline cowers in his presence."
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60ddf68e-e78e-4709-9c7a-c6e8cbb1f56f.jpg?1783942164"
        ruling("2009-10-01", "You may target any eight (or fewer) permanents. It's okay if any of them are already tapped, and it's okay if any of them are controlled by someone other than the defending player.")
        ruling("2009-10-01", "If a targeted permanent is untapped at the time its controller's next untap step begins, this ability has no effect on it. It won't apply at some later time when the targeted permanent is tapped.")
        ruling("2009-10-01", "If an affected permanent changes controllers before its old controller's next untap step, this ability will prevent it from being untapped during its new controller's next untap step.")
    }
}

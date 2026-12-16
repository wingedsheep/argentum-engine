package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Epochrasite — Future Sight #162
 * {2} · Artifact Creature — Construct · 1/1
 *
 * This creature enters with three +1/+1 counters on it if you didn't cast it from your hand.
 * When this creature dies, exile it with three time counters on it and it gains suspend.
 *
 * - The entry counters are a self [EntersWithCounters] replacement gated on "you didn't cast it
 *   from your hand": put onto the battlefield by an effect, or cast from anywhere else — including
 *   from exile via its own suspend — it enters as a 4/4.
 * - The dies trigger only acts on the card while it's still in the graveyard (CR 400.7: once it
 *   leaves, it's a new object). The exile is tracked, so the time counters and suspend go only on
 *   a card this actually exiled; the engine's suspend marker supplies the owner's-upkeep countdown
 *   and the free cast with haste.
 */
val Epochrasite = card("Epochrasite") {
    manaCost = "{2}"
    typeLine = "Artifact Creature — Construct"
    power = 1
    toughness = 1
    oracleText = "This creature enters with three +1/+1 counters on it if you didn't cast it from your hand.\n" +
        "When this creature dies, exile it with three time counters on it and it gains suspend. " +
        "(At the beginning of its owner's upkeep, they remove a time counter. When the last is removed, " +
        "they may cast this card without paying its mana cost. It has haste.)"

    replacementEffect(
        EntersWithCounters(
            count = 3,
            selfOnly = true,
            condition = Conditions.Not(Conditions.YouCastIt(Zone.HAND)),
        )
    )

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Pipeline {
            ifThen(Conditions.SourceInZone(Zone.GRAVEYARD)) {
                val self = gather(CardSource.Entity(EffectTarget.Self))
                val exiled = moveTracked(self, CardDestination.ToZone(Zone.EXILE))
                ifNotEmpty(exiled) {
                    run(Effects.Suspend(exiled.asTarget, timeCounters = 3))
                }
            }
        }
        description = "When this creature dies, exile it with three time counters on it and it gains suspend."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "162"
        artist = "Michael Bruinsma"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/7971f6a6-c26c-4f8f-8de7-afc40563967d.jpg?1783943092"
        ruling("2007-05-01", "Epochrasite will enter with three +1/+1 counters on it if you cast it from a zone other than your hand, or if an effect let you put it directly onto the battlefield.")
        ruling("2024-02-02", "A creature cast using suspend will enter the battlefield with haste. It will have haste until another player gains control of it.")
    }
}

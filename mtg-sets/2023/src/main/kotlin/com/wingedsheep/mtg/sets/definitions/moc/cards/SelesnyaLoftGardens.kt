package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MultiplyTokenCreation
import com.wingedsheep.sdk.scripting.ScaleCounterPlacement
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SelesnyaLoftGardens = card("Selesnya Loft Gardens") {
    colorIdentity = ""
    typeLine = "Plane — Ravnica"
    oracleText = "If an effect would create one or more tokens, it creates twice that many of those tokens instead.\nIf an effect would put one or more counters on a permanent, it puts twice that many of those counters on that permanent instead.\nWhenever chaos ensues, until end of turn, whenever you tap a land for mana, add one mana of any type that land produced."

    replacementEffect(MultiplyTokenCreation(appliesTo = EventPattern.TokenCreationEvent(controller = Player.Any)))

    replacementEffect(
        ScaleCounterPlacement(
            appliesTo = EventPattern.CounterPlacementEvent(counterType = null, recipient = Recipient.AnyPermanent),
            effectsOnly = true
        )
    )

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.GrantStaticAbility(
            AdditionalManaOnSourceTap(sourceFilter = GameObjectFilter.Land.youControl(), color = null),
            EffectTarget.Controller
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "156"
        artist = "Martina Pilcerova"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ea1537e5-b1a8-4735-acd4-9df627a8946c.jpg?1783917208"
        ruling("2012-06-01", "Effects that place a counter on a permanent include that permanent entering. For example, a creature that normally enters with one or more +1/+1 counters will enter that many +1/+1 counters on it. A planeswalker will enter with twice its starting loyalty counters.")
        ruling("2012-06-01", "Adding loyalty counters to a planeswalker in order to activate a loyalty ability isn't an effect, so those counters are not doubled.")
        ruling("2012-06-01", "Any -1/-1 counters that are placed on a creature because of wither or infect are also not doubled.")
        ruling("2012-06-01", "The chaos ability is cumulative. For example, if you roll {CHAOS} twice in a turn, tapping a land for mana will cause two mana abilities to trigger.")
    }
}

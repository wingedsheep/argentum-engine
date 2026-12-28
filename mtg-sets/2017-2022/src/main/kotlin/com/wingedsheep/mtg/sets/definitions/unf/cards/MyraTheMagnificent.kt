package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MyraTheMagnificent = card("Myra the Magnificent") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "RU"
    typeLine = "Legendary Creature — Human Performer"
    power = 2
    toughness = 4
    oracleText = "Whenever you cast an instant or sorcery spell from your hand, open an Attraction.\n" +
        "{X}, {T}: Exile target instant or sorcery card with mana value X from your graveyard and choose an Attraction you control that doesn't have a midway counter on it. Put a midway counter on it. For as long as that Attraction is on the battlefield, whenever you visit it, copy the exiled card. You may cast the copy without paying its mana cost."

    triggeredAbility {
        trigger = Triggers.you.casts(
            GameObjectFilter.InstantOrSorcery, requires = setOf(SpellCastPredicate.CastFromZone(Zone.HAND))
        )
        effect = Effects.OpenAttraction()
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        target(TargetFilter.InstantOrSorceryInYourGraveyard.manaValueEqualsX())
        val midway = CounterType.of("midway")
        effect = Effects.Pipeline {
            val exiled = moveTracked(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.EXILE))
            val available = gather(GameObjectFilter.Permanent.youControl().withSubtype("Attraction").withoutCounter(midway))
            val ride = chooseExactly(1, available, prompt = "Choose an Attraction without a midway counter")
            run(Effects.AddCountersToCollection(ride, midway))
            run(Effects.CreateDelayedTrigger(
                trigger = Triggers.you.visitsThisAttraction(),
                watchedTarget = ride.asTarget,
                expiry = DelayedTriggerExpiry.Never,
                carry = listOf(exiled),
                effect = Effects.If(
                    Conditions.CollectionContainsMatch(exiled),
                    Effects.Pipeline {
                        val copy = copyCard(exiled.asTarget)
                        run(Effects.May(
                            Effects.CastFromCollectionWithoutPayingCost(copy),
                            descriptionOverride = "You may cast the copy without paying its mana cost."
                        ))
                    }
                )
            ))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "175"
        artist = "Eric Wilkerson"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e57baea-00ee-49dc-80ce-a8c11a67a6db.jpg?1783920538"
        ruling("2022-10-07", "Myra’s activated ability targets only the instant or sorcery card in your graveyard. It doesn’t target the Attraction. You choose the Attraction as the ability is resolving.")
        ruling("2022-10-07", "Myra’s activated ability creates a delayed triggered ability that will trigger whenever you visit the chosen Attraction. This ability will continue to trigger as long as the Attraction is on the battlefield and the exiled card remains exiled, even if Myra leaves the battlefield, loses her abilities, or changes controllers. It will also continue to trigger if the Attraction somehow loses the midway counter.")
    }
}

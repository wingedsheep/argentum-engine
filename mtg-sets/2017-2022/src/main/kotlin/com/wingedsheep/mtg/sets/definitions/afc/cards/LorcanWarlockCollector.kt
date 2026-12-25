package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LorcanWarlockCollector = card("Lorcan, Warlock Collector") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Devil"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "Whenever a creature card is put into an opponent's graveyard from anywhere, you may pay life " +
        "equal to its mana value. If you do, put it onto the battlefield under your control. It's a " +
        "Warlock in addition to its other types.\n" +
        "If a Warlock you control would die, exile it instead."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken().ownedByOpponent()).changesZone(to = Zone.GRAVEYARD)
        effect = Effects.MayPay(
            cost = Effects.PayDynamicLife(DynamicAmounts.triggeringManaValue()),
            then = Effects.PutOntoBattlefieldFromGraveyard(
                EffectTarget.TriggeringEntity, underYourControl = true,
                entersWith = EntersWithCharacteristics(addedSubtypes = setOf(Subtype.WARLOCK))
            ),
            subject = EffectTarget.TriggeringEntity
        )
    }

    replacementEffect(
        RedirectZoneChange(
            newDestination = Zone.EXILE,
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Permanent.withSubtype("Warlock").youControl(),
                from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Andrew Mar"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f6f90ae-340c-4eb7-b091-58db550be742.jpg?1783926248"
        ruling("2021-07-23", "Lorcan's last ability affects all Warlocks you control, not only ones he collected from an opponent's graveyard.")
        ruling("2021-07-23", "Lorcan, Warlock Collector's second ability looks only at the type the card has in the graveyard, not the type it had in any other zone. For example, animated lands dying won't cause the ability to trigger. The opposite is also true. For example, if a creature that was cast as an Adventure is countered, it's a creature card in the graveyard and the triggered ability will trigger.")
    }
}

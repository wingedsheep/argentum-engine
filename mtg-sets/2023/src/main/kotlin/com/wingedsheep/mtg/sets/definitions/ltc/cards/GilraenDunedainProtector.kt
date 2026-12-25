package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EntryCounter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GilraenDunedainProtector = card("Gilraen, Dúnedain Protector") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Noble"
    power = 2
    toughness = 3
    oracleText = "{2}, {T}: Exile another target creature you control. You may return that card to the battlefield " +
        "under its owner's control. If you don't, at the beginning of the next end step, return that card " +
        "to the battlefield under its owner's control with a vigilance counter and a lifelink counter on it."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val t = target(TargetFilter.OtherCreatureYouControl)
        effect = Effects.Exile(t) then Effects.May(
            effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.EXILE),
            prompt = "Return that creature now?",
            otherwise = Effects.CreateDelayedTrigger(
                step = Step.END,
                effect = Effects.Move(
                    t, Zone.BATTLEFIELD, fromZone = Zone.EXILE,
                    entryCounters = listOf(EntryCounter(CounterType.VIGILANCE), EntryCounter(CounterType.LIFELINK))
                )
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Marie Magny"
        flavorText = "\"Ónen i-Estel Edain, ú-chebin estel anim.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/7/07efe592-5851-4577-b73f-0bb232feb68b.jpg?1783916036"
        ruling("2023-06-16", "When the card returns to the battlefield, it will be a new object with no connection to the card that was exiled. Auras attached to the exiled creature will be put into their owners' graveyards. Any Equipment will become unattached and remain on the battlefield. Any counters on the exiled creature will cease to exist.")
        ruling("2023-06-16", "If a token is exiled this way, it will cease to exist and won't return to the battlefield.")
    }
}

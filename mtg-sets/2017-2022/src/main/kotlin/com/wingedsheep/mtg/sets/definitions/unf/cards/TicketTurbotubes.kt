package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TicketTurbotubes = card("Ticket Turbotubes") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Add one mana of any color.\n" +
        "{3}, {T}: You get {TK} (a ticket counter)."

    activatedAbility {
        cost = Costs.Tap
        manaAbility = true
        timing = TimingRule.ManaAbility
        effect = Effects.AddAnyColorMana()
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Effects.AddCounters(CounterType.TICKET, 1, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "194"
        artist = "Matt Gaser"
        flavorText = "\"WE ARE FILLED WITH TICKETS. WE ARE FILLED WITH PURPOSE.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/0/6086ebe1-a8d4-4fd4-8d68-487553ce1405.jpg?1783920532"
        ruling("2022-10-07", "The last ability gives you a ticket counter, but it doesn’t enable you to put a sticker on anything. That ticket can be spent if another effect later allows you to put a sticker on something.")
    }
}

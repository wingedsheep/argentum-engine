package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TuskAndWhiskers = card("Tusk and Whiskers") {
    manaCost = "{3}{G}{W}"
    colorIdentity = "GW"
    typeLine = "Legendary Creature — Elephant Mouse Performer"
    power = 4
    toughness = 4
    oracleText = "Whenever you put an ability sticker on a creature, put a +1/+1 counter on that creature.\n" +
        "{2}{G}{W}, {T}: You get {TK}. You may put a sticker on a nonland permanent you own."

    triggeredAbility {
        trigger = Triggers.you.placesSticker(StickerKind.ABILITY, onCreature = true)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.TriggeringEntity)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{G}{W}"), Costs.Tap)
        effect = Effects.AddCounters(CounterType.TICKET, 1, EffectTarget.Controller) then
            Effects.PutSticker()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "182"
        artist = "Chris Seaman"
        flavorText = "Weighing in at a combined thirteen thousand pounds and two ounces."
        imageUri = "https://cards.scryfall.io/normal/front/9/0/903168f6-c195-47af-bdf7-b5748108d2a8.jpg?1783920535"
    }
}

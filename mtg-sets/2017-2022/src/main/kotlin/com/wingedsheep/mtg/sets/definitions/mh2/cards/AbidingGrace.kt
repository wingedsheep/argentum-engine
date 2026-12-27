package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AbidingGrace = card("Abiding Grace") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your end step, choose one —\n" +
        "• You gain 1 life.\n" +
        "• Return target creature card with mana value 1 from your graveyard to the battlefield."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = ModalEffect.chooseOne(
            Mode.noTarget(Effects.GainLife(1), "Gain 1 life"),
            mode("Return target creature card with mana value 1 from your graveyard to the battlefield") {
                val creature = target(TargetFilter.CreatureInYourGraveyard.manaValue(1))
                effect = Effects.Move(creature, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
            }
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "1"
        artist = "Ravenna Tran"
        flavorText = "\"Into the smothering dark, Serra spoke a single word: 'Hope.'\"\n—*Song of All*, canto 2"
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db113c47-c403-4c7f-9fa9-212c977df8d1.jpg?1783926898"
        ruling("2021-06-18", "If a creature card in your graveyard has {X} in its mana cost, X is 0 when determining its mana value.")
    }
}

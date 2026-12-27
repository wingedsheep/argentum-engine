package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Bioplasm = card("Bioplasm") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ooze"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature attacks, exile the top card of your library. If it's a creature card, this creature gets +X/+Y until end of turn, where X is the exiled creature card's power and Y is its toughness."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1))
            val exiled = moveTracked(top, CardDestination.ToZone(Zone.EXILE))
            ifNotEmpty(exiled, filter = GameObjectFilter.Creature) {
                run(Effects.ModifyStats(
                    DynamicAmounts.nonNegative(DynamicAmounts.powerOf(exiled.asTarget)),
                    DynamicAmounts.nonNegative(DynamicAmounts.toughnessOf(exiled.asTarget)),
                    EffectTarget.Self
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Jon Foster"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/7170a1db-3502-4caf-a54b-bd0df0d93f2d.jpg"
        ruling("2014-02-01", "The reminder text printed on Bioplasm is no longer correct. Abilities that define a creature's power (and toughness) apply in every zone. The value of * is defined by such an ability.")
    }
}

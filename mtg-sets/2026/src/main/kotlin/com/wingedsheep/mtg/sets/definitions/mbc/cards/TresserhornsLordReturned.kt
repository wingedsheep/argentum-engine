package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TresserhornsLordReturned = card("Tresserhorn's Lord, Returned") {
    manaCost = "{2}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Zombie Noble"
    power = 10
    toughness = 4
    oracleText = "Trample, indestructible\n" +
        "When Tresserhorn's Lord enters, sacrifice him unless you sacrifice three creatures, pay 3 life, " +
        "and have target opponent draw three cards.\n" +
        "Whenever you sacrifice a creature, draw a card."

    keywords(Keyword.TRAMPLE, Keyword.INDESTRUCTIBLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Opponent)
        effect = Effects.If(
            Conditions.LifeAtLeast(3),
            Effects.MayPay(
                Effects.SacrificeOwn(GameObjectFilter.Creature, 3),
                Effects.PayLife(3) then Effects.DrawCards(3, t),
                otherwise = Effects.SacrificeTarget(EffectTarget.Self)
            ),
            Effects.SacrificeTarget(EffectTarget.Self)
        )
    }

    triggeredAbility {
        trigger = Triggers.you.sacrifices(GameObjectFilter.Creature)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Helge C. Balzer"
        flavorText = "In Lim-Dûl's stead may he forever reign."
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d58e9893-c05d-4ab0-93b8-b2754ed24e5d.jpg?1792741790"
    }
}

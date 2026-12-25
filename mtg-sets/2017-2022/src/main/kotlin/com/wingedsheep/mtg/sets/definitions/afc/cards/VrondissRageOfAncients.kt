package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VrondissRageOfAncients = card("Vrondiss, Rage of Ancients") {
    manaCost = "{3}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Dragon Barbarian"
    power = 5
    toughness = 4
    oracleText = "Enrage — Whenever Vrondiss is dealt damage, you may create a 5/4 red and green Dragon Spirit " +
        "creature token with \"When this token deals damage, sacrifice it.\"\n" +
        "Whenever you roll one or more dice, you may have Vrondiss deal 1 damage to itself."

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage()
        effect = Effects.May(
            Effects.CreateToken(
                power = 5, toughness = 4, colors = setOf(Color.RED, Color.GREEN),
                creatureTypes = setOf("Dragon", "Spirit"),
                triggeredAbilities = listOf(
                    TriggeredAbility.create(
                        trigger = Triggers.self.dealsDamage(),
                        effect = Effects.SacrificeTarget(EffectTarget.Self)
                    )
                ),
                imageUri = "https://cards.scryfall.io/normal/front/b/9/b997ace9-ea21-437c-b9cd-128d02f58fa7.jpg?1783926351"
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.you.rollsDice()
        effect = Effects.May(Effects.DealDamage(1, EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/683ca7f0-e9df-459b-a8e3-cf80b39c732d.jpg?1783926258"
    }
}

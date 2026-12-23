package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LordOfTresserhorn = card("Lord of Tresserhorn") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Zombie"
    power = 10
    toughness = 4
    oracleText = "When Lord of Tresserhorn enters, you lose 2 life, you sacrifice two creatures, and target " +
        "opponent draws two cards.\n" +
        "{B}: Regenerate Lord of Tresserhorn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val opponent = target(Targets.Opponent)
        effect = Effects.LoseLife(2, EffectTarget.Controller) then
            Effects.SacrificeOwn(GameObjectFilter.Creature, count = 2) then
            Effects.DrawCards(2, opponent)
    }

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "112"
        artist = "Anson Maddocks"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fc9497a-42bf-4d78-afaf-67645514ade4.jpg?1783947165"
        ruling("2004-10-04", "When Lord of Tresserhorn enters, if you have zero or one other creature on the battlefield, Lord of Tresserhorn itself will be sacrificed as part of its ability's effect. Regeneration won't save it. The rest of the effect still happens.")
        ruling("2004-10-04", "Since this is a loss of life and not a payment, your life total can be reduced below zero by this.")
    }
}

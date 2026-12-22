package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TarPitWarrior = card("Tar Pit Warrior") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Cyclops Warrior"
    power = 3
    toughness = 4
    oracleText = "When this creature becomes the target of a spell or ability, sacrifice it."

    triggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "70"
        artist = "George Pratt"
        flavorText = "\"The cyclops shrugged off savage blows, but casual insults made him weep.\"\n—Azeworai, \"The Cyclops who Couldn't\""
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e1283190-094e-4a9f-bf67-f9fd05778744.jpg?1783946991"
    }
}

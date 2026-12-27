package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Paliano = card("Paliano") {
    colorIdentity = ""
    typeLine = "Plane — Fiora"
    oracleText = "When one or more creatures you control deal combat damage to a player, if there is no monarch, you become the monarch.\nWhenever chaos ensues, create a 1/1 black Assassin creature token with deathtouch and haste."

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.youControl()).dealCombatDamageToAPlayer()
        interveningIf = Conditions.Not(Conditions.Any(Conditions.YouAreTheMonarch, Conditions.AnOpponentIsTheMonarch))
        effect = Effects.BecomeMonarch()
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.CreateToken(
            1, 1, setOf(Color.BLACK), setOf("Assassin"), setOf(Keyword.DEATHTOUCH, Keyword.HASTE),
            imageUri = "https://cards.scryfall.io/normal/front/f/d/fdfdf8c9-38ca-4471-9152-45cfb288b07d.jpg?1783916650"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "62"
        artist = "Piotr Dura"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe509cef-83e5-48d9-a9ec-e187ab65b5e0.jpg?1783917263"
    }
}

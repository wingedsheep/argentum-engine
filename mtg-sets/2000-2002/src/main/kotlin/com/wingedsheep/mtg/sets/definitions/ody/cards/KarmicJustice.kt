package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KarmicJustice = card("Karmic Justice") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever a spell or ability an opponent controls destroys a noncreature permanent you control, " +
        "you may destroy target permanent that opponent controls."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.NoncreaturePermanent.youControl()).leaves(destroyedByOpponent = true)
        val t = target(TargetFilter(GameObjectFilter.Permanent.controlledByTriggeringPlayer()))
        effect = Effects.May(Effects.Destroy(t))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Ray Lago"
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c2ffb8e7-7ae3-4846-b3da-ca6b4598eb7c.jpg?1783945278"
        ruling("2023-09-01", "If a spell or ability an opponent controls destroys Karmic Justice, Karmic Justice's ability will trigger.")
        ruling("2023-09-01", "Spells and abilities that cause you to sacrifice permanents will not cause Karmic Justice's ability to trigger.")
    }
}

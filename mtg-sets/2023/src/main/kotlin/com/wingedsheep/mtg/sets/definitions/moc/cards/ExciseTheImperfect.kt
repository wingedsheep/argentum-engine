package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val ExciseTheImperfect = card("Excise the Imperfect") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Exile target nonland permanent. Its controller incubates X, where X is its mana value. (They " +
        "create an Incubator token with X +1/+1 counters on it and \"{2}: Transform this token.\" It " +
        "transforms into a 0/0 Phyrexian artifact creature.)"

    spell {
        val t = target(TargetFilter.NonlandPermanent)
        effect = Effects.Pipeline {
            val owner = storePlayer(Player.ControllerOf("that permanent", t))
            val value = storeNumber(DynamicAmounts.manaValueOf(t))
            run(Effects.Exile(t))
            run(Effects.ForEachPlayer(owner.asPlayers, Effects.Incubate(value.amount)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Denis Zhbankov"
        flavorText = "\"Riddles are but petty diversions. Phyrexia is the only truth.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec4d501d-dacf-4f49-8756-f1190e244405.jpg?1783917290"
        ruling("2023-04-14", "If the nonland permanent is an illegal target at the time Excise the Imperfect tries to resolve, it won't resolve and none of its effects will happen. Its controller won't incubate.")
    }
}

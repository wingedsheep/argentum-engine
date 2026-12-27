package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CounterTarget
import com.wingedsheep.sdk.scripting.effects.CounterTargetSource

val UnsettledMariner = card("Unsettled Mariner") {
    manaCost = "{W}{U}"
    colorIdentity = "UW"
    typeLine = "Creature — Shapeshifter"
    power = 2
    toughness = 2
    oracleText = "Changeling (This card is every creature type.)\n" +
        "Whenever you or a permanent you control becomes the target of a spell or ability an opponent controls, counter that spell or ability unless its controller pays {1}."

    keywords(Keyword.CHANGELING)

    val counter = Effects.CounterUnlessPays(
        "{1}", target = CounterTarget.SpellOrAbility, targetSource = CounterTargetSource.TriggeringEntity
    )
    triggeredAbility {
        trigger = Triggers.you.becomesTarget(byOpponent = true)
        effect = counter
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.youControl()).becomesTarget(byOpponent = true)
        effect = counter
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "216"
        artist = "John Stanko"
        flavorText = "The call of the sea shapes many souls."
        imageUri = "https://cards.scryfall.io/normal/front/e/a/eaea2e54-ee50-47b9-a2a5-e3353831248c.jpg?1783933078"
        ruling("2019-06-14", "If you and a permanent you control each become the targets of the same spell or ability an opponent controls, Unsettled Mariner’s ability will trigger twice. The same is true if two permanents you control each become the targets of the same spell or ability an opponent controls.")
        ruling("2019-06-14", "If a spell or ability an opponent controls targets only you or only one permanent you control, but it targets you or that permanent multiple times, Unsettled Mariner’s ability triggers only once.")
    }
}

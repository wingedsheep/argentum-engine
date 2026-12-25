package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SchemaThief = card("Schema Thief") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Vedalken Rogue Artificer"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever this creature deals combat damage to a player, create a token that's a copy of target " +
        "artifact that player controls."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter(GameObjectFilter.Artifact.controlledByTriggeringPlayer()))
        effect = Effects.CreateTokenCopyOfTarget(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Artur Treffner"
        flavorText = "\"An intriguing design, but it would be much better without all that oil.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/6/963fa041-5388-4fe5-97f6-2cd0e61808ce.jpg?1783917286"
        ruling("2023-04-14", "If the copied artifact is copying something else, then the token enters the battlefield as whatever that artifact copied.")
        ruling("2023-04-14", "If the copied artifact is a token, the token that’s created copies the original characteristics of that token as stated by the effect that created that token.")
        ruling("2023-04-14", "Any enters-the-battlefield abilities of the copied artifact will trigger when the token enters the battlefield. Any “as [this artifact] enters the battlefield” or “[this artifact] enters the battlefield with” abilities of the copied artifact will also work.")
        ruling("2023-04-14", "Each of the tokens copy exactly what was printed on the original artifact and nothing else (unless that artifact is copying something else or is a token; see below). It doesn’t copy whether that artifact is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2023-04-14", "If the copied artifact has {X} in its mana cost, X is 0.")
    }
}

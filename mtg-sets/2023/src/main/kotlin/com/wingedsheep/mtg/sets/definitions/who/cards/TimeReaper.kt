package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TimeReaper = card("Time Reaper") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Alien Horror"
    power = 4
    toughness = 4
    oracleText = "Flying, haste\n" +
        "Consume Anomaly — Whenever this creature deals combat damage to a player, put target face-up card " +
        "they own in exile on the bottom of their library. If you do, you gain 3 life."

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        val t = target(TargetFilter(GameObjectFilter.Any.ownedByTriggeringPlayer().faceUp(), zone = Zone.EXILE))
        effect = Effects.IfYouDo(Effects.Move(t, Zone.LIBRARY, fromZone = Zone.EXILE, placement = ZonePlacement.Bottom), Effects.GainLife(3), successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.MOVED_TO_LIBRARY))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "71"
        artist = "Helge C. Balzer"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/da05bca9-a756-4492-b085-221daa384a93.jpg?1783914656"
        ruling("2023-10-13", "Most cards in exile are face up and can be targeted by Time Reaper's triggered ability. A card is face down in the exile zone only if the effect or action that put it there specifically says it puts it there face down (like the foretell ability).")
    }
}

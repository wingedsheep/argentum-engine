package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ExsanguinatorCavalry = card("Exsanguinator Cavalry") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Knight"
    power = 2
    toughness = 3
    oracleText = "Menace, lifelink\n" +
        "Whenever a Knight you control deals combat damage to a player, put a +1/+1 counter on that " +
        "creature and create a Blood token. (It's an artifact with \"{1}, {T}, Discard a card, Sacrifice " +
        "this token: Draw a card.\")"

    keywords(Keyword.MENACE, Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withSubtype("Knight")).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.TriggeringEntity) then Effects.CreateBlood()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Quintin Gleim"
        imageUri = "https://cards.scryfall.io/normal/front/e/f/efbd35cd-8f5c-4698-b4e2-f6b1f61cd653.jpg?1783917285"
        ruling("2025-01-24", "If an effect refers to a Blood token, it means any artifact token with the subtype Blood, even if it has gained other subtypes.")
        ruling("2025-01-24", "Some triggered abilities trigger \"whenever you sacrifice a Blood token.\" These abilities trigger regardless of why you sacrificed that Blood token.")
        ruling("2025-01-24", "You can't sacrifice a Blood token to pay multiple costs.")
    }
}

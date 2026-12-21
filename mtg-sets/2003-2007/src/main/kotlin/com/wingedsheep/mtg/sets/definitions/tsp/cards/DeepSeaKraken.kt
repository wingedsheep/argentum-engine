package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Deep-Sea Kraken — Time Spiral #56
 * {7}{U}{U}{U} · Creature — Kraken · 6/6 · Rare
 *
 * This creature can't be blocked.
 * Suspend 9—{2}{U}
 * Whenever an opponent casts a spell, if this card is suspended, remove a time counter from it.
 *
 * The third ability functions from exile (`triggerZone = Zone.EXILE`, as Nihilith's does); there
 * the card's owner controls it, so "an opponent" is relative to the owner. "If this card is
 * suspended" is the CR 702.62b definition (`suspended()`: exiled, has suspend, has a time
 * counter), checked as an intervening-if. The removal is mandatory, and taking the last counter
 * off fires suspend's own cast trigger, whatever removed it.
 */
val DeepSeaKraken = card("Deep-Sea Kraken") {
    manaCost = "{7}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Kraken"
    power = 6
    toughness = 6
    oracleText = "This creature can't be blocked.\n" +
        "Suspend 9—{2}{U} (Rather than cast this card from your hand, you may pay {2}{U} and exile it with nine time counters on it. At the beginning of your upkeep, remove a time counter. When the last is removed, you may cast it without paying its mana cost. It has haste.)\n" +
        "Whenever an opponent casts a spell, if this card is suspended, remove a time counter from it."

    flags(AbilityFlag.CANT_BE_BLOCKED)
    keywordAbility(KeywordAbility.suspend("{2}{U}", 9))

    triggeredAbility {
        trigger = Triggers.anOpponent.casts()
        triggerZone = Zone.EXILE
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Any.suspended())
        effect = Effects.RemoveCounters(CounterType.TIME, 1, EffectTarget.Self)
        description = "Whenever an opponent casts a spell, if this card is suspended, remove a time counter from it."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "Christopher Moeller"
        flavorText = "The rift remained open for days, sluicing ancient seawater. It closed only after the last great tentacle squirmed its way through."
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e050532-e245-4eea-90a5-03e3e410dcbe.jpg?1783943245"
        ruling("2024-02-02", "If an effect refers to a \"suspended card,\" that means a card that (1) has suspend, (2) is in exile, and (3) has one or more time counters on it.")
        ruling("2024-02-02", "When the last time counter is removed, the second triggered ability of suspend (the one that lets you cast the card) triggers. It doesn't matter why the last time counter was removed or what effect removed it.")
    }
}

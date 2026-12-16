package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Nihilith
 * {4}{B}{B}
 * Creature — Horror
 * 4/4
 * Fear
 * Suspend 7—{1}{B}
 * Whenever a card is put into an opponent's graveyard from anywhere, if this card is suspended, you
 * may remove a time counter from this card.
 *
 * The third ability functions from exile (`triggerZone = Zone.EXILE`, as Cosima's voyage trigger
 * does); there the card's owner controls it, so "an opponent" is relative to the owner. The trigger
 * is Vulturous Zombie's "a card … from anywhere" — tokens are excluded, per the ruling. "If this
 * card is suspended" is the CR 702.62b definition (`suspended()`: exiled, has suspend, has a time
 * counter), checked as an intervening-if. Taking the last counter off fires suspend's own cast
 * trigger, whatever removed it.
 */
val Nihilith = card("Nihilith") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 4
    toughness = 4
    oracleText = "Fear (This creature can't be blocked except by artifact creatures and/or black creatures.)\n" +
        "Suspend 7—{1}{B} (Rather than cast this card from your hand, you may pay {1}{B} and exile it with seven time counters on it. At the beginning of your upkeep, remove a time counter. When the last is removed, you may cast it without paying its mana cost. It has haste.)\n" +
        "Whenever a card is put into an opponent's graveyard from anywhere, if this card is suspended, you may remove a time counter from this card."

    keywords(Keyword.FEAR)
    keywordAbility(KeywordAbility.suspend("{1}{B}", 7))

    triggeredAbility {
        trigger = Triggers.a(
            GameObjectFilter.Any
                .withCardPredicate(CardPredicate.IsNontoken)
                .ownedByOpponent()
        ).changesZone(to = Zone.GRAVEYARD)
        triggerZone = Zone.EXILE
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Any.suspended())
        optional = true
        effect = Effects.RemoveCounters(CounterType.TIME, 1, EffectTarget.Self)
        description = "Whenever a card is put into an opponent's graveyard from anywhere, if this card " +
            "is suspended, you may remove a time counter from this card."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Dave Allsop"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/11a431fa-e98c-434a-9138-b4bcc86edde8.jpg?1783943112"
        ruling("2007-05-01", "If a token is put into an opponent's graveyard from the battlefield, or a copy of a spell is put into an opponent's graveyard from the stack, Nihilith's ability will not trigger, because the ability references \"a card.\"")
        ruling("2024-02-02", "If an effect refers to a \"suspended card,\" that means a card that (1) has suspend, (2) is in exile, and (3) has one or more time counters on it.")
        ruling("2024-02-02", "When the last time counter is removed, the second triggered ability of suspend (the one that lets you cast the card) triggers. It doesn't matter why the last time counter was removed or what effect removed it.")
    }
}

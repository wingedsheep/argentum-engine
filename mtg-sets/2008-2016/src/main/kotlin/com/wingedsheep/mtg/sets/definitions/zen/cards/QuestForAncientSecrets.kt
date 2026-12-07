package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Quest for Ancient Secrets
 * {U}
 * Enchantment
 * Whenever a card is put into your graveyard from anywhere, you may put a quest counter on this
 * enchantment.
 * Remove five quest counters from this enchantment and sacrifice it: Target player shuffles their
 * graveyard into their library.
 *
 * The counter trigger is a per-card zone change to the graveyard with no origin (Soulcipher Board,
 * Profane Memento) — deliberately not the batching `Triggers.oneOrMore(...).putIntoYourGraveyard()`,
 * since "a card" triggers once per card: milling three cards offers three counters. A card always
 * goes to its owner's graveyard, so "your graveyard" is `ownedByYou()`; `nontoken()` is the printed
 * word "card" — a dying token never counts. The payoff is Cranial Archive's graveyard-shuffle shape.
 */
val QuestForAncientSecrets = card("Quest for Ancient Secrets") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever a card is put into your graveyard from anywhere, you may put a quest counter on this enchantment.\n" +
        "Remove five quest counters from this enchantment and sacrifice it: Target player shuffles their graveyard into their library."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.nontoken().ownedByYou()).changesZone(to = Zone.GRAVEYARD)
        optional = true
        effect = Effects.AddCounters(CounterType.QUEST, 1, EffectTarget.Self)
        description = "Whenever a card is put into your graveyard from anywhere, you may put a quest counter on this enchantment."
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.RemoveCounterFromSelf(CounterType.QUEST, 5),
            Costs.SacrificeSelf,
        )
        target(Targets.Player)
        effect = Effects.Pipeline {
            val graveyardCards = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.TargetPlayer))
            move(graveyardCards, CardDestination.ToZone(Zone.LIBRARY, Player.TargetPlayer, ZonePlacement.Shuffled))
        }
        description = "Remove five quest counters from this enchantment and sacrifice it: Target player " +
            "shuffles their graveyard into their library."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "59"
        artist = "Mike Bierek"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0de22b67-968e-49e1-ae96-6dd0ee75cd54.jpg?1783942161"
    }
}

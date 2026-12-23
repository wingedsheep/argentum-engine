package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Pardic Dragon — Time Spiral #173
 * {4}{R}{R} · Creature — Dragon · 4/4 · Rare
 *
 * Flying
 * {R}: This creature gets +1/+0 until end of turn.
 * Suspend 2—{R}{R}
 * Whenever an opponent casts a spell, if this card is suspended, that player may put a time counter
 * on this card.
 *
 * The last ability functions from exile, as Deep-Sea Kraken's does. The Dragon's owner controls it,
 * but the caster (`Player.TriggeringPlayer`) decides and puts the counter.
 */
val PardicDragon = card("Pardic Dragon") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "{R}: This creature gets +1/+0 until end of turn.\n" +
        "Suspend 2—{R}{R} (Rather than cast this card from your hand, you may pay {R}{R} and exile it with two time counters on it. At the beginning of your upkeep, remove a time counter. When the last is removed, you may cast it without paying its mana cost. It has haste.)\n" +
        "Whenever an opponent casts a spell, if this card is suspended, that player may put a time counter on this card."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    keywordAbility(KeywordAbility.suspend("{R}{R}", 2))

    triggeredAbility {
        trigger = Triggers.anOpponent.casts()
        triggerZone = Zone.EXILE
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Any.suspended())
        effect = Effects.ForEachPlayer(
            Player.TriggeringPlayer,
            Effects.May(Effects.AddCounters(CounterType.TIME, 1, EffectTarget.Self)),
        )
        description = "Whenever an opponent casts a spell, if this card is suspended, that player may put a time counter on this card."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "173"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad47d954-dda8-412a-b69b-a213bbd2f309.jpg?1783943217"
        ruling("2024-02-02", "If an effect refers to a \"suspended card,\" that means a card that (1) has suspend, (2) is in exile, and (3) has one or more time counters on it.")
    }
}

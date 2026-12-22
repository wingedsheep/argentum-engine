package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.div
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Curse of the Cabal — Time Spiral #99
 * {9}{B} · Sorcery · Rare
 *
 * Target player sacrifices half the permanents they control of their choice, rounded down.
 * Suspend 2—{2}{B}{B}
 * At the beginning of each player's upkeep, if this card is suspended, that player may sacrifice a
 * permanent of their choice. If the player does, put two time counters on this card.
 *
 * The last ability functions from exile, where the card's owner controls it. `ForEachPlayer` over
 * the triggering player makes the player whose upkeep it is the one who picks (or declines) and
 * sacrifices. The counters are gated on a permanent really having been sacrificed: a player whom an
 * opponent's ability can't cause to sacrifice (Sigarda, Host of Herons) gets no counters for the
 * attempt.
 */
val CurseOfTheCabal = card("Curse of the Cabal") {
    manaCost = "{9}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player sacrifices half the permanents they control of their choice, rounded down.\n" +
        "Suspend 2—{2}{B}{B} (Rather than cast this card from your hand, you may pay {2}{B}{B} and exile it with two time counters on it. At the beginning of your upkeep, remove a time counter. When the last is removed, you may cast it without paying its mana cost.)\n" +
        "At the beginning of each player's upkeep, if this card is suspended, that player may sacrifice a permanent of their choice. If the player does, put two time counters on this card."

    keywordAbility(KeywordAbility.suspend("{2}{B}{B}", 2))

    spell {
        val player = target(Targets.Player)
        effect = Effects.Sacrifice(
            filter = GameObjectFilter.Permanent,
            count = DynamicAmounts.battlefield(player.asPlayer, GameObjectFilter.Permanent).count() / 2,
            target = player,
        )
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        triggerZone = Zone.EXILE
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Any.suspended())
        effect = Effects.ForEachPlayer(
            Player.TriggeringPlayer,
            Effects.MayPay(
                cost = Effects.SacrificeOwn(GameObjectFilter.Permanent),
                then = Effects.If(
                    condition = Conditions.YouSacrificedThisWay,
                    then = Effects.AddCounters(CounterType.TIME, 2, EffectTarget.Self),
                ),
                descriptionOverride = "You may sacrifice a permanent. If you do, put two time counters on " +
                    "Curse of the Cabal.",
            ),
        )
        description = "At the beginning of each player's upkeep, if this card is suspended, that player may " +
            "sacrifice a permanent of their choice. If the player does, put two time counters on this card."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "99"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d4323aa6-a1fb-42ee-9634-3747129fde3b.jpg?1783943235"
        ruling("2024-02-02", "If the spell requires any targets, those targets are chosen when the spell is finally cast, not when it's exiled.")
        ruling("2024-02-02", "If an effect refers to a \"suspended card,\" that means a card that (1) has suspend, (2) is in exile, and (3) has one or more time counters on it.")
        ruling("2024-02-02", "When the last time counter is removed, the second triggered ability of suspend (the one that lets you cast the card) triggers. It doesn't matter why the last time counter was removed or what effect removed it.")
    }
}

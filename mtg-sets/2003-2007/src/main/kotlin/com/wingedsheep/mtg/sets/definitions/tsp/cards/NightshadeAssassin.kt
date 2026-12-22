package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.madness
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Nightshade Assassin — Time Spiral #121
 * {2}{B}{B} · Creature — Human Assassin · 2/1 · Uncommon
 *
 * First strike
 * When this creature enters, you may reveal X black cards in your hand. If you do, target creature
 * gets -X/-X until end of turn.
 * Madness {1}{B}
 *
 * The target is chosen as the ability goes on the stack (the Assassin itself is legal, and forced
 * when it is alone); how many cards to reveal, and which, is chosen on resolution. Declining and
 * revealing zero cards are the same outcome, so one zero-or-more selection covers the "may".
 */
val NightshadeAssassin = card("Nightshade Assassin") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Assassin"
    power = 2
    toughness = 1
    oracleText = "First strike\n" +
        "When this creature enters, you may reveal X black cards in your hand. If you do, target creature gets -X/-X until end of turn.\n" +
        "Madness {1}{B} (If you discard this card, discard it into exile. When you do, cast it for its madness cost or put it into your graveyard.)"

    keywords(Keyword.FIRST_STRIKE)
    madness("{1}{B}")

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creature = target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            val blackCards = gather(
                CardSource.FromZone(Zone.HAND, Player.You, GameObjectFilter.Any.withColor(Color.BLACK))
            )
            val revealed = chooseAnyNumber(
                from = blackCards,
                prompt = "Reveal any number of black cards from your hand. The target creature gets -1/-1 for each"
            )
            reveal(revealed)
            run(Effects.ModifyStats(-revealed.count, -revealed.count, creature))
        }
        description = "When this creature enters, you may reveal X black cards in your hand. If you do, target creature gets -X/-X until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "121"
        artist = "Alan Pollack"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e57492c-ca26-4f75-a27e-5c54967534ea.jpg?1783943230"
        ruling("2021-03-19", "You choose how many cards to reveal and which as Nightshade Assassin's triggered ability resolves. Players can't take actions between the time you reveal cards and the time the target creature gets -X/-X.")
        ruling("2021-03-19", "If the target creature becomes an illegal target, you don't reveal any cards.")
    }
}

package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Puppeteer Clique
 * {3}{B}{B}
 * Creature — Faerie Wizard
 * 3/2
 * Flying
 * When this creature enters, put target creature card from an opponent's graveyard onto the
 * battlefield under your control. It gains haste. At the beginning of your next end step, exile it.
 * Persist
 *
 * Coalstoke Gearhulk's composition: a move with `controllerOverride = Controller` (a bare move to the
 * battlefield returns the card to its owner), a permanent haste grant (no duration in the oracle
 * text), and a delayed exile gated to the controller's own end step (`NEXT_END_STEP` +
 * `fireOnPlayer = You`). Persist returns the Clique as a new object, so its enters trigger fires again.
 */
val PuppeteerClique = card("Puppeteer Clique") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Faerie Wizard"
    oracleText = "Flying\n" +
        "When this creature enters, put target creature card from an opponent's graveyard onto the " +
        "battlefield under your control. It gains haste. At the beginning of your next end step, exile it.\n" +
        "Persist (When this creature dies, if it had no -1/-1 counters on it, return it to the battlefield " +
        "under its owner's control with a -1/-1 counter on it.)"
    power = 3
    toughness = 2

    keywords(Keyword.FLYING, Keyword.PERSIST)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val stolen = target(TargetFilter(GameObjectFilter.Creature.ownedByOpponent(), zone = Zone.GRAVEYARD))
        effect = Effects.Move(stolen, Zone.BATTLEFIELD, controllerOverride = EffectTarget.Controller) then
            Effects.GrantKeyword(Keyword.HASTE, stolen, Duration.Permanent) then
            Effects.CreateDelayedTrigger(
                step = Step.END,
                effect = Effects.Exile(stolen),
                timing = DelayedTriggerTiming.NEXT_END_STEP,
                fireOnPlayer = EffectTarget.PlayerRef(Player.You)
            )
        description = "When this creature enters, put target creature card from an opponent's graveyard " +
            "onto the battlefield under your control. It gains haste. At the beginning of your next end " +
            "step, exile it."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "75"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6ff839e1-6f76-4a24-a87c-d4589b1abf66.jpg?1789037466"
        ruling(
            "2013-06-07",
            "When a permanent with persist returns to the battlefield, it's a new object with no memory of " +
                "or connection to its previous existence."
        )
    }
}

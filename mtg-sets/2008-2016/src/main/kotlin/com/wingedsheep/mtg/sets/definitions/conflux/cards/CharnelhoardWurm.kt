package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Charnelhoard Wurm
 * {4}{B}{R}{G}
 * Creature — Wurm
 * 6/6
 * Trample
 * Whenever this creature deals damage to an opponent, you may return target card from your graveyard
 * to your hand.
 *
 * The trigger is Hypnotic Specter's `dealsDamage(Recipient.Opponent)`; the payoff is Eternal
 * Witness's optional graveyard-card target moved to hand. Targets are chosen as the trigger goes on
 * the stack, so a Wurm that died to simultaneous combat damage is already in the graveyard and may
 * target itself (2009-02-01 ruling).
 */
val CharnelhoardWurm = card("Charnelhoard Wurm") {
    manaCost = "{4}{B}{R}{G}"
    colorIdentity = "BGR"
    typeLine = "Creature — Wurm"
    oracleText = "Trample\nWhenever this creature deals damage to an opponent, you may return target card from your graveyard to your hand."
    power = 6
    toughness = 6
    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.Opponent)
        optional = true
        val t = target(TargetFilter(GameObjectFilter.Any.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.HAND)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "100"
        artist = "Lars Grant-West"
        flavorText = "Jund's dragons hoard only sangrite crystals. Its wurms aren't so picky."
        imageUri = "https://cards.scryfall.io/normal/front/a/b/abb7e1ec-572f-4e78-8f12-0a8034e9d0f6.jpg?1783942471"
        ruling("2009-02-01", "If Charnelhoard Wurm is dealt lethal damage at the same time it deals damage to an opponent, Charnelhoard Wurm will be in your graveyard by the time you put its ability on the stack. In that case, you can target it with its own ability.")
    }
}

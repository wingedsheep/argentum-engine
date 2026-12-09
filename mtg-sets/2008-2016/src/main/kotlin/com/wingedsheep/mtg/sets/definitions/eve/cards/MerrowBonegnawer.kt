package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Merrow Bonegnawer
 * {B}
 * Creature — Merfolk Rogue
 * 1/1
 * {T}: Target player exiles a card from their graveyard.
 * Whenever you cast a black spell, you may untap this creature.
 *
 * The tap ability is the Scrabbling Claws shape: the targeted player chooses which of their own
 * graveyard cards to exile (Gather → Select → Move with [Chooser.TargetPlayer]); an empty
 * graveyard makes it a no-op.
 */
val MerrowBonegnawer = card("Merrow Bonegnawer") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Merfolk Rogue"
    power = 1
    toughness = 1
    oracleText = "{T}: Target player exiles a card from their graveyard.\n" +
        "Whenever you cast a black spell, you may untap this creature."

    activatedAbility {
        val player = target(Targets.Player)
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val graveyard = gather(
                CardSource.FromZone(Zone.GRAVEYARD, player.asPlayer)
            )
            val chosen = chooseExactly(
                1,
                from = graveyard,
                chooser = Chooser.TargetPlayer,
                prompt = "Exile a card from your graveyard"
            )
            exile(chosen, owner = player.asPlayer)
        }
        description = "{T}: Target player exiles a card from their graveyard."
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.BLACK))
        optional = true
        effect = Effects.Untap(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "37"
        artist = "Jim Nelson"
        flavorText = "Banished to the Dark Meanders for hideous crimes, some merrows find a taste for the darkness . . . and the dead."
        imageUri = "https://cards.scryfall.io/normal/front/0/9/09e49aa4-ac23-49b1-b9b7-49d45b56b21d.jpg?1783942687"
        ruling("2008-08-01", "The targeted player chooses which card to exile.")
    }
}

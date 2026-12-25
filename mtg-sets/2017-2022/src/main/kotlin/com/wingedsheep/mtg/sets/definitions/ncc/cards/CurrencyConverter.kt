package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CurrencyConverter = card("Currency Converter") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever you discard a card, you may exile that card from your graveyard.\n" +
        "{2}, {T}: Draw a card, then discard a card.\n" +
        "{T}: Put a card exiled with this artifact into its owner's graveyard. If it's a land card, create " +
        "a Treasure token. If it's a nonland card, create a 2/2 black Rogue creature token."

    triggeredAbility {
        trigger = Triggers.you.discards()
        effect = Effects.May(Effects.Move(EffectTarget.TriggeringEntity, Zone.EXILE, fromZone = Zone.GRAVEYARD, linkToSource = true))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.DrawCards(1) then
            Effects.Discard(1)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val cards = gather(CardSource.FromLinkedExile())
            val chosen = chooseExactly(1, cards, prompt = "Choose an exiled card to put into its owner’s graveyard")
            val moved = moveTracked(chosen, CardDestination.ToZone(Zone.GRAVEYARD), unlinkFromSource = true)
            ifNotEmpty(moved, GameObjectFilter.Land) { run(Effects.CreateTreasure()) }
            ifNotEmpty(moved, GameObjectFilter.Nonland) {
                run(Effects.CreateToken(
                    power = 2, toughness = 2, colors = setOf(Color.BLACK), creatureTypes = setOf("Rogue"),
                    imageUri = "https://cards.scryfall.io/normal/front/0/6/06e503b9-a822-4c42-b478-1f598bc5941d.jpg?1783922961"
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Sean Murray"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/187b6719-e5ed-4615-a00b-3313ceca055b.jpg?1783923344"
    }
}

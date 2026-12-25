package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val TombFortress = card("Tomb Fortress") {
    colorIdentity = "B"
    typeLine = "Land"
    oracleText = "This land enters tapped.\n" +
        "{T}: Add {B}.\n" +
        "{2}{B}{B}{B}, {T}, Exile this land: Mill four cards, then return a creature card from your " +
        "graveyard to the battlefield. Activate only as a sorcery."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLACK)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{B}{B}{B}"), Costs.Tap, Costs.ExileSelf)
        effect = Effects.Pipeline {
            mill(4)
            val cards = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Creature))
            val chosen = chooseExactly(1, cards, prompt = "Return a creature card to the battlefield")
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "168"
        artist = "Josu Solano"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5ffd1a43-5613-4058-9e51-fd3cc1585651.jpg?1783920809"
        ruling("2022-10-07", "The creature card that you return to the battlefield doesn't have to be one of the cards you milled. It can be a card that was already in your graveyard before you milled.")
    }
}

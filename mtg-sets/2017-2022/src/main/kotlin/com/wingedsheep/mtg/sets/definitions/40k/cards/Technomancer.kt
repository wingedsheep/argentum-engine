package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction
import com.wingedsheep.sdk.scripting.references.Player

val Technomancer = card("Technomancer") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Necron Wizard"
    power = 5
    toughness = 1
    oracleText = "When this creature enters, mill three cards, then return any number of artifact creature cards " +
        "with total mana value 6 or less from your graveyard to the battlefield."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            run(Patterns.Library.mill(3))
            val candidates = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.ArtifactCreature))
            val chosen = chooseAnyNumber(
                from = candidates,
                prompt = "Return artifact creatures with total mana value 6 or less",
                restrictions = listOf(SelectionRestriction.TotalManaValueAtMost(6))
            )
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "David Álvarez"
        flavorText = "\"Witchcraft or technology, it is blasphemous, and it must be stopped.\"\n—Inquisitor Greyfax"
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c160c1f7-714e-444a-ab74-c64c3a099a48.jpg?1783920903"
        ruling("2022-10-07", "If a card in your graveyard has an {X} in its mana cost, X is zero.")
        ruling("2022-10-07", "The artifact creature cards you choose don't need to be cards that you milled. You may choose cards that were already in your graveyard before you milled.")
    }
}

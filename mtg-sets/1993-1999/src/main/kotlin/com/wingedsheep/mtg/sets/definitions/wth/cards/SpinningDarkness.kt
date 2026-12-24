package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpinningDarkness = card("Spinning Darkness") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "You may exile the top three black cards of your graveyard rather than pay this spell's mana cost.\n" +
        "Spinning Darkness deals 3 damage to target nonblack creature. You gain 3 life."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{0}"),
        additionalCosts = listOf(
            Costs.additional.ExileCards(
                count = 3,
                filter = GameObjectFilter.Any.withColor(Color.BLACK),
                topOnly = true
            )
        )
    )

    spell {
        val creature = target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.DealDamage(3, creature) then Effects.GainLife(3)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "81"
        artist = "John Coulthart"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58e64a8e-84b1-416c-9fa7-8b10130dc9e9.jpg?1783946731"
        ruling("2008-04-01", "The “top” card of your graveyard is the card that was put there most recently.")
        ruling("2008-04-01", "Players may not rearrange the cards in their graveyards. This is a little-known rule because new cards that care about graveyard order haven’t been printed in years.")
        ruling("2008-04-01", "If an effect or rule puts two or more cards into the same graveyard at the same time, the owner of those cards may arrange them in any order.")
        ruling("2008-04-01", "The last thing that happens to a resolving instant or sorcery spell is that it’s put into its owner’s graveyard. —Example: You cast Wrath of God. All creatures on the battlefield are destroyed. You arrange all the cards put into your graveyard this way in any order you want. The other players in the game do the same to the cards that are put into their graveyards. Then you put Wrath of God into your graveyard, on top of the other cards.")
        ruling("2008-04-01", "Say you’re the owner of both a permanent and an Aura that’s attached to it. If both the permanent and the Aura are destroyed at the same time (by Akroma’s Vengeance, for example), you decide the order they’re put into your graveyard. If just the enchanted permanent is destroyed, it’s put into your graveyard first. Then, after state-based actions are checked, the Aura (which is no longer attached to anything) is put into your graveyard on top of it.")
    }
}

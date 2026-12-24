package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ZombieScavengers = card("Zombie Scavengers") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 3
    toughness = 1
    oracleText = "Exile the top creature card of your graveyard: Regenerate this creature."

    activatedAbility {
        cost = Costs.ExileTopOfGraveyard(filter = GameObjectFilter.Creature)
        effect = Effects.Regenerate(EffectTarget.Self)
        description = "Exile the top creature card of your graveyard: Regenerate this creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "87"
        artist = "Patrick Kochakji"
        flavorText = "\"Pick a shell upon my shore and put it to your ear. That sound isn't the sea, but the whispers of the fallen.\"\n—Crovax"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2ec786b1-6097-4e97-99b0-571d6e3e73e7.jpg?1783946730"
        ruling("2008-04-01", "The “top” card of your graveyard is the card that was put there most recently.")
        ruling("2008-04-01", "Players may not rearrange the cards in their graveyards. This is a little-known rule because new cards that care about graveyard order haven’t been printed in years.")
        ruling("2008-04-01", "If an effect or rule puts two or more cards into the same graveyard at the same time, the owner of those cards may arrange them in any order.")
        ruling("2008-04-01", "The last thing that happens to a resolving instant or sorcery spell is that it’s put into its owner’s graveyard. —Example: You cast Wrath of God. All creatures on the battlefield are destroyed. You arrange all the cards put into your graveyard this way in any order you want. The other players in the game do the same to the cards that are put into their graveyards. Then you put Wrath of God into your graveyard, on top of the other cards.")
        ruling("2008-04-01", "Say you’re the owner of both a permanent and an Aura that’s attached to it. If both the permanent and the Aura are destroyed at the same time (by Akroma’s Vengeance, for example), you decide the order they’re put into your graveyard. If just the enchanted permanent is destroyed, it’s put into your graveyard first. Then, after state-based actions are checked, the Aura (which is no longer attached to anything) is put into your graveyard on top of it.")
    }
}

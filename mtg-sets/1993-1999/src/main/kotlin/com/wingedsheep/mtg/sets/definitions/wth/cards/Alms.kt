package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Alms = card("Alms") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "{1}, Exile the top card of your graveyard: Prevent the next 1 damage that would be dealt to " +
        "target creature this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.ExileTopOfGraveyard())
        val creature = target(TargetFilter.Creature)
        effect = Effects.PreventNextDamage(1, creature)
        description = "{1}, Exile the top card of your graveyard: Prevent the next 1 damage that would be dealt to target creature this turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "3"
        artist = "Rogério Vilela"
        flavorText = "\"Helping people is mostly a matter of teaching them to help themselves.\"\n—Sisay, journal"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97382dd8-2754-4ca3-8ba8-d655acaf22ac.jpg?1783946750"
        ruling("2008-04-01", "If an effect or rule puts two or more cards into the same graveyard at the same time, the owner of those cards may arrange them in any order.")
        ruling("2008-04-01", "The “top” card of your graveyard is the card that was put there most recently.")
        ruling("2008-04-01", "Players may not rearrange the cards in their graveyards. This is a little-known rule because new cards that care about graveyard order haven’t been printed in years.")
        ruling("2008-04-01", "The last thing that happens to a resolving instant or sorcery spell is that it’s put into its owner’s graveyard. —Example: You cast Wrath of God. All creatures on the battlefield are destroyed. You arrange all the cards put into your graveyard this way in any order you want. The other players in the game do the same to the cards that are put into their graveyards. Then you put Wrath of God into your graveyard, on top of the other cards.")
        ruling("2008-04-01", "Say you’re the owner of both a permanent and an Aura that’s attached to it. If both the permanent and the Aura are destroyed at the same time (by Akroma’s Vengeance, for example), you decide the order they’re put into your graveyard. If just the enchanted permanent is destroyed, it’s put into your graveyard first. Then, after state-based actions are checked, the Aura (which is no longer attached to anything) is put into your graveyard on top of it.")
    }
}

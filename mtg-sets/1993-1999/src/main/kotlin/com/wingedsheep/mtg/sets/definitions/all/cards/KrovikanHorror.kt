package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KrovikanHorror = card("Krovikan Horror") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror Spirit"
    power = 2
    toughness = 2
    oracleText = "At the beginning of the end step, if this card is in your graveyard with a creature card directly " +
        "above it, you may return this card to your hand.\n" +
        "{1}, Sacrifice a creature: This creature deals 1 damage to any target."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        triggerZone = Zone.GRAVEYARD
        interveningIf = Conditions.SourceInGraveyardWithAbove(GameObjectFilter.Creature)
        effect = Effects.May(Effects.Move(EffectTarget.Self, Zone.HAND))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Sacrifice(GameObjectFilter.Creature))
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
        description = "{1}, Sacrifice a creature: This creature deals 1 damage to any target."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "Christopher Rush"
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e1f3cb1c-6bde-4b55-b5bc-5b64b56930f2.jpg?1783947185"
        ruling("2008-10-01", "A card is \"directly above\" another card in your graveyard if it was put into that graveyard later and there are no cards in between the two.")
        ruling("2008-10-01", "Players may not rearrange the cards in their graveyards.")
        ruling("2008-10-01", "If an effect or rule puts two or more cards into the same graveyard at the same time, the owner of those cards may arrange them in any order.")
        ruling("2008-10-01", "The last thing that happens to a resolving instant or sorcery spell is that it's put into its owner's graveyard. Example: You cast Wrath of God. All creatures on the battlefield are destroyed. You arrange all the cards put into your graveyard this way in any order you want. The other players in the game do the same to the cards that are put into their graveyards. Then you put Wrath of God into your graveyard, on top of the other cards.")
        ruling("2008-10-01", "Say you're the owner of both a permanent and an Aura that's attached to it. If both the permanent and the Aura are destroyed at the same time (by Akroma's Vengeance, for example), you decide the order they're put into your graveyard. If just the enchanted permanent is destroyed, it's put into your graveyard first. Then, after state-based actions are checked, the Aura (which is no longer attached to anything) is put into your graveyard on top of it.")
    }
}

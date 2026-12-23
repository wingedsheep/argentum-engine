package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WanderingMage = card("Wandering Mage") {
    manaCost = "{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Creature — Human Cleric Wizard"
    power = 0
    toughness = 3
    oracleText = "{W}, Pay 1 life: Prevent the next 2 damage that would be dealt to target creature this turn.\n" +
        "{U}: Prevent the next 1 damage that would be dealt to target Cleric or Wizard creature this turn.\n" +
        "{B}, Put a -1/-1 counter on a creature you control: Prevent the next 2 damage that would be dealt " +
        "to target player or planeswalker this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.PayLife(1))
        val creature = target(TargetFilter.Creature)
        effect = Effects.PreventNextDamage(2, creature)
    }

    activatedAbility {
        cost = Costs.Mana("{U}")
        val creature = target(TargetFilter.Creature.withAnySubtype("Cleric", "Wizard"))
        effect = Effects.PreventNextDamage(1, creature)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.Blight(1))
        val recipient = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.PreventNextDamage(2, recipient)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "111"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d9b1b6c-1f02-4918-bb5c-2dbcdb0997ec.jpg?1783947165"
        ruling("2009-10-01", "The second ability checks that the targeted creature is a Cleric or Wizard only at the time the ability is activated and at the time it resolves. It doesn’t check at the time the damage is actually prevented.")
        ruling("2009-10-01", "If you activate Wandering Mage’s third ability, you put the -1/-1 counter on a creature you control as a cost. That means it happens when you activate the ability, not when it resolves. If paying the cost causes the only creature you control to have 0 toughness, it’s put into the graveyard before you can pay the cost again.")
    }
}

package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OupheVandals = card("Ouphe Vandals") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ouphe Rogue"
    power = 2
    toughness = 2
    oracleText = "{G}, Sacrifice this creature: Counter target activated ability from an artifact source and " +
        "destroy that artifact if it's on the battlefield. (Mana abilities can't be targeted.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.SacrificeSelf)
        val ability = target(TargetFilter.ActivatedAbilityOnStack.abilitySourceMatches(GameObjectFilter.Artifact))
        effect = Effects.Pipeline {
            val source = storeEntity(EffectTarget.SourceOfAbility(ability))
            run(Effects.CounterAbility())
            destroy(source)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "90"
        artist = "Thomas M. Baxa"
        flavorText = "The ouphes finally managed to still the clockwork monstrosity by catching themselves in its cogs."
        imageUri = "https://cards.scryfall.io/normal/front/8/9/896e08f8-7608-4137-9a58-f6eda8f84313.jpg?1783944389"
        ruling("2016-06-08", "Activated abilities contain a colon. They’re generally written “[Cost]: [Effect].” Some keywords are activated abilities and will have colons in their reminder text.")
        ruling("2004-12-01", "The ability targets an ability on the stack, not the artifact, so it can destroy an artifact with protection from green or one that can’t be targeted by spells and abilities.")
    }
}

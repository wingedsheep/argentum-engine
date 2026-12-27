package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.ReplaceDamageWith
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KillSuitCultist = card("Kill-Suit Cultist") {
    manaCost = "{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Goblin Berserker"
    power = 1
    toughness = 1
    oracleText = "This creature attacks each combat if able.\n" +
        "{B}, Sacrifice this creature: The next time damage would be dealt to target creature this turn, destroy that creature instead."

    staticAbility {
        ability = MustAttack()
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.SacrificeSelf)
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantReplacementEffect(
            replacement = ReplaceDamageWith(Effects.Destroy(EffectTarget.Self)),
            target = t,
            duration = Duration.NextUse("damage would be dealt to that creature")
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "65"
        artist = "Alex Horley-Orlandelli"
        flavorText = "Dressed to kill."
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b37c96bb-6844-4c73-8b32-099bde7bd9f1.jpg?1783943421"
        ruling("2006-05-01", "This ability causes a creature to be destroyed instead of being dealt damage. Damage replaced this way isn’t dealt, and effects that would happen based on this damage (such as Demonfire’s “exile it” effect) don’t happen.")
    }
}

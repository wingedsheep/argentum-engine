package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NinThePainArtist = card("Nin, the Pain Artist") {
    manaCost = "{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Vedalken Wizard"
    power = 1
    toughness = 1
    oracleText = "{X}{U}{R}, {T}: Nin deals X damage to target creature. That creature's controller draws X cards."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{U}{R}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        val x = DynamicAmounts.xValue()
        effect = Effects.DealDamage(x, creature) then Effects.DrawCards(x, EffectTarget.TargetController)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "213"
        artist = "Brad Rigney"
        flavorText = "\"Your body is a delicate instrument that tells me truths. These devices help me 'tune' that instrument.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e2cc5d00-c8b8-4670-aee3-b14f40ffaefa.jpg?1783941173"
        ruling("2011-09-22", "If the ability resolves, but the damage is prevented or redirected, the controller of the targeted creature will draw X cards, regardless of how much damage was dealt or what the damage was ultimately dealt to.")
        ruling("2011-09-22", "If the damage is lethal, the cards are drawn before the creature is destroyed (the next time state-based actions are checked).")
        ruling("2011-09-22", "If the creature is an illegal target when Nin's ability tries to resolve, it won't resolve and none of its effects will happen. No player will draw cards.")
        ruling("2011-09-22", "The effect is not optional. The creature's controller can't choose to draw fewer than X cards.")
        ruling("2011-09-22", "You may choose a value for X that's greater than the creature's toughness. Its controller will draw that many cards.")
    }
}

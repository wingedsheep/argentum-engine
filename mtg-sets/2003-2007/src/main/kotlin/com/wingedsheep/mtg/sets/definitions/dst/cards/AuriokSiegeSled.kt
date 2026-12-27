package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AuriokSiegeSled = card("Auriok Siege Sled") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Juggernaut"
    power = 3
    toughness = 5
    oracleText = "{1}: Target artifact creature blocks this creature this turn if able.\n" +
        "{1}: Target artifact creature can't block this creature this turn."

    activatedAbility {
        cost = Costs.Mana("{1}")
        val t = target(TargetFilter(GameObjectFilter.ArtifactCreature))
        effect = Effects.ForceBlock(t)
        description = "Target artifact creature blocks this creature this turn if able"
    }

    activatedAbility {
        cost = Costs.Mana("{1}")
        val t = target(TargetFilter(GameObjectFilter.ArtifactCreature))
        effect = Effects.CantBlock(t, attacker = EffectTarget.Self)
        description = "Target artifact creature can't block this creature this turn"
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "105"
        artist = "Jim Murray"
        flavorText = "Everything in its path is either pushed aside or ground under."
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d3808b1-41df-467a-9779-70bbdfbefa6f.jpg?1783944429"
        ruling("2004-12-01", "Remember that an effect that says you “can’t” do something overrides an effect that says you can or must do something. If you activate both of Auriok Siege Sled’s abilities on the same creature, that creature can’t block Auriok Siege Sled this turn.")
    }
}

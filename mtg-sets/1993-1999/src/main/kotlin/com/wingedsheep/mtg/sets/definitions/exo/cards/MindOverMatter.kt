package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MindOverMatter = card("Mind Over Matter") {
    manaCost = "{2}{U}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Discard a card: You may tap or untap target artifact, creature, or land."

    activatedAbility {
        cost = Costs.Discard()
        val t = target(TargetFilter(GameObjectFilter.Artifact or GameObjectFilter.Creature or GameObjectFilter.Land))
        effect = Effects.May(Effects.Modal(
            modes = listOf(Mode.noTarget(Effects.Tap(t)), Mode.noTarget(Effects.Untap(t))),
            countsAsModalSpell = false
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "40"
        artist = "Keith Parkinson"
        flavorText = "Lyna turned to the figure beside her. \"They're gone. What now?\"\n\"As ever,\" said Urza, \"we wait.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/e/6e091dd6-149f-46ea-bae0-224e79e3aacb.jpg?1783946523"
    }
}

package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DwarvenDriller = card("Dwarven Driller") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dwarf"
    power = 2
    toughness = 2
    oracleText = "{T}: Destroy target land unless its controller has this creature deal 2 damage to them."

    activatedAbility {
        cost = Costs.Tap
        val land = target(TargetFilter.Land)
        val controller = EffectTarget.PlayerRef(Player.ControllerOf("target land"))
        effect = Effects.May(
            Effects.DealDamage(2, controller),
            otherwise = Effects.Destroy(land),
            decisionMaker = controller,
            prompt = "Take 2 damage to save the land?",
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "85"
        artist = "Edward P. Beard, Jr."
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69d815d3-7e33-4de9-aa36-ff5ffb893d73.jpg"
    }
}

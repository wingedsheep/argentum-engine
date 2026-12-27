package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KrarkClanEngineers = card("Krark-Clan Engineers") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Artificer"
    power = 2
    toughness = 2
    oracleText = "{R}, Sacrifice two artifacts: Destroy target artifact."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.SacrificeMultiple(2, GameObjectFilter.Artifact))
        val t = target(TargetFilter.Artifact)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "70"
        artist = "Pete Venters"
        flavorText = "\"Well, I jammed the whatsit into the whackdoodle, but I think I broke the thingamajigger.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/1/2110a5e2-31e1-4a63-96cd-56295f67d436.jpg?1783944394"
    }
}

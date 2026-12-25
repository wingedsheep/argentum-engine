package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BlightGrenade = card("Blight Grenade") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy target creature.\n" +
        "All creatures get -3/-3 until end of turn."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Destroy(t) then Patterns.Group.modifyStatsForAll(-3, -3, GroupFilter.AllCreatures)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Alexey Kruglov"
        flavorText = "Blight grenades—which induce horrendous effects on their victims—have no impact on the Death Guard, who gladly use the devices in extreme close quarters with the enemy."
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88cdcf69-e04d-46ab-9cce-76f1fac5bc40.jpg?1783920928"
        ruling("2022-10-07", "If Blight Grenade's target is no longer legal as it tries to resolve, it will be removed from the stack and no creatures will get -3/-3.")
    }
}

package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val CrashLanding = card("Crash Landing") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature with flying loses flying until end of turn. Crash Landing deals damage to that creature equal to the number of Forests you control."

    spell {
        val creature = target(TargetFilter(GameObjectFilter.Creature.withKeyword(Keyword.FLYING)))
        val forests = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype(Subtype.FOREST)).count()
        effect = Effects.RemoveKeyword(Keyword.FLYING, creature) then Effects.DealDamage(forests, creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "82"
        artist = "Darrell Riche"
        flavorText = "\"The other guilds think they're untouchable. It's time we brought them back down to earth.\"\n—Ghut Rak, Gruul guildmage"
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8683546-85b7-4658-91be-91ef65fb3fc3.jpg"
        ruling("2006-02-01", "Crash Landing can't target a creature without flying just to deal damage to it.")
    }
}

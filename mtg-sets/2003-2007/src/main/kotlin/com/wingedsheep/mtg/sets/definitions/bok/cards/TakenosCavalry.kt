package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TakenosCavalry = card("Takeno's Cavalry") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Samurai Archer"
    power = 1
    toughness = 1
    oracleText = "Bushido 1 (Whenever this creature blocks or becomes blocked, it gets +1/+1 until end of turn.)\n" +
        "{T}: This creature deals 1 damage to target attacking or blocking Spirit."

    keywordAbility(KeywordAbility.bushido(1))

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.AttackingOrBlockingCreature.withSubtype("Spirit"))
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "24"
        artist = "Darrell Riche"
        flavorText = "At night he perfected his aim, shooting spiderwebs by starlight."
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0cf9cd2e-5cf6-4959-abf2-56b686b636a3.jpg?1783944210"
    }
}

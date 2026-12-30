package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EllieVengefulHunter = card("Ellie, Vengeful Hunter") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Human Survivor"
    power = 3
    toughness = 1
    oracleText = "Pay 2 life, Sacrifice another creature: Ellie deals 2 damage to target player and gains indestructible until end of turn.\n" +
        "Partner—Survivors (You can have two commanders if both have this ability.)"

    activatedAbility {
        cost = Costs.Composite(Costs.PayLife(2), Costs.SacrificeAnother(GameObjectFilter.Creature))
        val player = target(Targets.Player)
        effect = Effects.DealDamage(2, player) then
            Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.Self)
    }

    keywordAbility(KeywordAbility.partnerNamed("Survivors"))

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2203"
        artist = "Irvin Rodriguez"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dd0b3ace-91aa-46b7-8265-b8bc22dff5f7.jpg?1783905136"
    }
}

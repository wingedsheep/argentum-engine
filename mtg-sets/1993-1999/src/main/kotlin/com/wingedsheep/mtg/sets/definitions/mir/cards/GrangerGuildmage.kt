package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GrangerGuildmage = card("Granger Guildmage") {
    manaCost = "{G}"
    colorIdentity = "WRG"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{R}, {T}: This creature deals 1 damage to any target and 1 damage to you.\n" +
        "{W}, {T}: Target creature gains first strike until end of turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap)
        val recipient = target(Targets.Any)
        effect = Effects.DealDamage(1, recipient) then Effects.DealDamage(1, EffectTarget.Controller)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        val creature = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.FIRST_STRIKE, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "220"
        artist = "Dan Frazier"
        flavorText = "Leave no mouth agape, no stomach unfilled.\n—Granger Guild maxim"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f495b27-3eed-4962-b69a-b86f9fc6a9a7.jpg?1783947065"
    }
}
